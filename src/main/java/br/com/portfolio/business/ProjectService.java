package br.com.portfolio.business;

import br.com.portfolio.business.exception.ConflictException;
import br.com.portfolio.business.exception.NotFoundException;
import br.com.portfolio.business.exception.ValidationException;
import br.com.portfolio.domain.Member;
import br.com.portfolio.domain.Project;
import br.com.portfolio.domain.ProjectStatus;
import br.com.portfolio.domain.RiskCalculator;
import br.com.portfolio.dto.PageResponse;
import br.com.portfolio.dto.ProjectFilter;
import br.com.portfolio.dto.ProjectResponse;
import br.com.portfolio.dto.ProjectWriteRequest;
import br.com.portfolio.persistence.MemberGateway;
import br.com.portfolio.persistence.ProjectRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.ejb.Stateless;
import javax.inject.Inject;

@Stateless
public class ProjectService {
    @Inject
    private ProjectRepository projectRepository;
    @Inject
    private MemberGateway memberGateway;
    @Inject
    private ProjectMapper mapper;
    @Inject
    private RiskCalculator riskCalculator;
    @Inject
    private ClockProvider clock;

    public ProjectService() {
    }

    public ProjectService(ProjectRepository projectRepository, MemberGateway memberGateway,
                          ProjectMapper mapper, RiskCalculator riskCalculator, ClockProvider clock) {
        this.projectRepository = projectRepository;
        this.memberGateway = memberGateway;
        this.mapper = mapper;
        this.riskCalculator = riskCalculator;
        this.clock = clock;
    }

    public ProjectResponse create(ProjectWriteRequest request) {
        ProjectData data = validateRequest(request);
        Member manager = requireMember(request.getManagerId());
        Set<Member> team = resolveTeam(request.getMemberIds(), null, true);
        Project project = new Project(data.name, data.startDate, data.plannedEndDate, data.actualEndDate,
                data.totalBudget, data.description, manager, team);
        return mapper.toResponse(projectRepository.save(project));
    }

    public ProjectResponse update(Long id, ProjectWriteRequest request) {
        Project project = requireProject(id);
        ProjectData data = validateRequest(request);
        Member manager = requireMember(request.getManagerId());
        Set<Member> team = resolveTeam(request.getMemberIds(), id, project.getStatus().isActive());
        project.updateDetails(data.name, data.startDate, data.plannedEndDate, data.actualEndDate,
                data.totalBudget, data.description, manager);
        project.replaceMembers(team);
        return mapper.toResponse(projectRepository.save(project));
    }

    public ProjectResponse findById(Long id) {
        return mapper.toResponse(requireProject(id));
    }

    public PageResponse<ProjectResponse> search(ProjectFilter filter, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ValidationException("INVALID_PAGE", "Pagina deve ser >= 0 e tamanho deve estar entre 1 e 100.");
        }
        List<Project> matching = new ArrayList<Project>();
        for (Project project : projectRepository.search(filter)) {
            if (filter == null || filter.getRisk() == null
                    || filter.getRisk() == riskCalculator.calculate(project.getTotalBudget(), project.getStartDate(), project.getPlannedEndDate())) {
                matching.add(project);
            }
        }

        long offset = (long) page * (long) size;
        int from = offset >= matching.size() ? matching.size() : (int) offset;
        int to = Math.min(from + size, matching.size());
        List<ProjectResponse> content = new ArrayList<ProjectResponse>();
        for (Project project : matching.subList(from, to)) {
            content.add(mapper.toResponse(project));
        }
        return new PageResponse<ProjectResponse>(content, page, size, matching.size());
    }

    public ProjectResponse changeStatus(Long id, ProjectStatus status) {
        if (status == null) {
            throw new ValidationException("STATUS_REQUIRED", "O novo status e obrigatorio.");
        }
        Project project = requireProject(id);
        project.transitionTo(status, clock.today());
        return mapper.toResponse(projectRepository.save(project));
    }

    public ProjectResponse replaceMembers(Long id, List<Long> memberIds) {
        Project project = requireProject(id);
        Set<Member> team = resolveTeam(memberIds, id, project.getStatus().isActive());
        project.replaceMembers(team);
        return mapper.toResponse(projectRepository.save(project));
    }

    public void delete(Long id) {
        Project project = requireProject(id);
        project.assertCanBeDeleted();
        projectRepository.delete(project);
    }

    private ProjectData validateRequest(ProjectWriteRequest request) {
        if (request == null) {
            throw new ValidationException("BODY_REQUIRED", "O corpo da requisicao e obrigatorio.");
        }
        String name = trim(request.getName());
        String description = trim(request.getDescription());
        if (name == null || name.length() > 160) {
            throw new ValidationException("INVALID_NAME", "Nome e obrigatorio e deve ter no maximo 160 caracteres.");
        }
        if (description == null || description.length() > 4000) {
            throw new ValidationException("INVALID_DESCRIPTION", "Descricao e obrigatoria e deve ter no maximo 4000 caracteres.");
        }
        if (request.getManagerId() == null) {
            throw new ValidationException("MANAGER_REQUIRED", "Gerente responsavel e obrigatorio.");
        }
        Date startDate = mapper.parseRequiredDate(request.getStartDate(), "startDate");
        Date plannedEndDate = mapper.parseRequiredDate(request.getPlannedEndDate(), "plannedEndDate");
        Date actualEndDate = mapper.parseDate(request.getActualEndDate(), "actualEndDate");
        BigDecimal budget = request.getTotalBudget();
        if (budget == null || budget.signum() < 0) {
            throw new ValidationException("INVALID_BUDGET", "Orcamento deve ser informado e nao pode ser negativo.");
        }
        if (plannedEndDate.before(startDate)) {
            throw new ValidationException("INVALID_PERIOD", "Previsao de termino nao pode ser anterior ao inicio.");
        }
        if (actualEndDate != null && actualEndDate.before(startDate)) {
            throw new ValidationException("INVALID_ACTUAL_END_DATE", "Data real de termino nao pode ser anterior ao inicio.");
        }
        riskCalculator.calculate(budget, startDate, plannedEndDate);
        return new ProjectData(name, startDate, plannedEndDate, actualEndDate, budget, description);
    }

    private Set<Member> resolveTeam(List<Long> memberIds, Long excludedProjectId, boolean enforceActiveLimit) {
        if (memberIds == null || memberIds.size() < 1 || memberIds.size() > 10) {
            throw new ValidationException("TEAM_SIZE", "O projeto deve ter entre 1 e 10 membros.");
        }
        Set<Long> uniqueIds = new HashSet<Long>(memberIds);
        if (uniqueIds.size() != memberIds.size() || uniqueIds.contains(null)) {
            throw new ValidationException("INVALID_TEAM", "A lista de membros nao pode conter valores nulos ou repetidos.");
        }
        Set<Member> team = new LinkedHashSet<Member>();
        for (Long memberId : memberIds) {
            Member member = requireMemberForUpdate(memberId);
            if (!member.isEmployee()) {
                throw new ValidationException("MEMBER_NOT_EMPLOYEE", "Apenas membros com atribuicao funcionario podem ser associados.");
            }
            if (enforceActiveLimit && projectRepository.countActiveProjectsForMember(memberId, excludedProjectId) >= 3) {
                throw new ConflictException("MEMBER_ACTIVE_PROJECT_LIMIT",
                        "O membro " + memberId + " ja esta alocado em 3 projetos ativos.");
            }
            team.add(member);
        }
        return team;
    }

    private Project requireProject(Long id) {
        Project project = id == null ? null : projectRepository.findById(id);
        if (project == null) {
            throw new NotFoundException("PROJECT_NOT_FOUND", "Projeto nao encontrado.");
        }
        return project;
    }

    private Member requireMember(Long id) {
        Member member = id == null ? null : memberGateway.findById(id);
        if (member == null) {
            throw new NotFoundException("MEMBER_NOT_FOUND", "Membro " + id + " nao encontrado na API mockada.");
        }
        return member;
    }

    private Member requireMemberForUpdate(Long id) {
        Member member = id == null ? null : memberGateway.findByIdForUpdate(id);
        if (member == null) {
            throw new NotFoundException("MEMBER_NOT_FOUND", "Membro " + id + " nao encontrado na API mockada.");
        }
        return member;
    }

    private String trim(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    private static class ProjectData {
        private final String name;
        private final Date startDate;
        private final Date plannedEndDate;
        private final Date actualEndDate;
        private final BigDecimal totalBudget;
        private final String description;

        private ProjectData(String name, Date startDate, Date plannedEndDate, Date actualEndDate,
                            BigDecimal totalBudget, String description) {
            this.name = name;
            this.startDate = startDate;
            this.plannedEndDate = plannedEndDate;
            this.actualEndDate = actualEndDate;
            this.totalBudget = totalBudget;
            this.description = description;
        }
    }
}
