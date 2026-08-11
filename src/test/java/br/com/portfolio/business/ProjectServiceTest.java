package br.com.portfolio.business;

import static br.com.portfolio.TestData.member;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import br.com.portfolio.TestData;
import br.com.portfolio.business.exception.ConflictException;
import br.com.portfolio.business.exception.ValidationException;
import br.com.portfolio.domain.Member;
import br.com.portfolio.domain.Project;
import br.com.portfolio.domain.ProjectStatus;
import br.com.portfolio.domain.RiskCalculator;
import br.com.portfolio.domain.RiskLevel;
import br.com.portfolio.dto.PageResponse;
import br.com.portfolio.dto.ProjectFilter;
import br.com.portfolio.dto.ProjectResponse;
import br.com.portfolio.dto.ProjectWriteRequest;
import br.com.portfolio.persistence.MemberGateway;
import br.com.portfolio.persistence.ProjectRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;

public class ProjectServiceTest {
    private FakeProjectRepository projects;
    private FakeMemberGateway members;
    private ProjectService service;

    @Before
    public void setUp() {
        projects = new FakeProjectRepository();
        members = new FakeMemberGateway();
        members.add(member(1, "Ana", "funcionário"));
        members.add(member(2, "Bruno", "gerente"));
        RiskCalculator calculator = new RiskCalculator();
        ProjectMapper mapper = new ProjectMapper(calculator);
        service = new ProjectService(projects, members, mapper, calculator, new FixedClock());
    }

    @Test
    public void shouldCreateProjectWithCalculatedRiskAndInitialStatus() {
        ProjectResponse response = service.create(validRequest());
        assertNotNull(response.getId());
        assertEquals(ProjectStatus.EM_ANALISE, response.getStatus());
        assertEquals(RiskLevel.BAIXO, response.getRisk());
        assertEquals(1, response.getMembers().size());
    }

    @Test(expected = ValidationException.class)
    public void shouldRejectNonEmployeeTeamMember() {
        ProjectWriteRequest request = validRequest();
        request.setMemberIds(Collections.singletonList(2L));
        service.create(request);
    }

    @Test(expected = ValidationException.class)
    public void shouldRequireAtLeastOneMember() {
        ProjectWriteRequest request = validRequest();
        request.setMemberIds(Collections.<Long>emptyList());
        service.create(request);
    }

    @Test(expected = ConflictException.class)
    public void shouldRejectFourthActiveProjectForMember() {
        projects.activeCounts.put(1L, 3L);
        service.create(validRequest());
    }

    @Test(expected = ConflictException.class)
    public void shouldRejectSkippedTransition() {
        ProjectResponse project = service.create(validRequest());
        service.changeStatus(project.getId(), ProjectStatus.ANALISE_APROVADA);
    }

    @Test
    public void shouldAllowSequentialTransitionAndCancellation() {
        ProjectResponse project = service.create(validRequest());
        ProjectResponse advanced = service.changeStatus(project.getId(), ProjectStatus.ANALISE_REALIZADA);
        assertEquals(ProjectStatus.ANALISE_REALIZADA, advanced.getStatus());
        ProjectResponse cancelled = service.changeStatus(project.getId(), ProjectStatus.CANCELADO);
        assertEquals(ProjectStatus.CANCELADO, cancelled.getStatus());
    }

    @Test(expected = ConflictException.class)
    public void shouldBlockDeletionWhenStarted() {
        ProjectResponse response = service.create(validRequest());
        service.changeStatus(response.getId(), ProjectStatus.ANALISE_REALIZADA);
        service.changeStatus(response.getId(), ProjectStatus.ANALISE_APROVADA);
        service.changeStatus(response.getId(), ProjectStatus.INICIADO);
        service.delete(response.getId());
    }

    @Test
    public void shouldAllowDeletionWhenPlannedBecauseRuleIsExplicit() {
        ProjectResponse response = service.create(validRequest());
        service.changeStatus(response.getId(), ProjectStatus.ANALISE_REALIZADA);
        service.changeStatus(response.getId(), ProjectStatus.ANALISE_APROVADA);
        service.changeStatus(response.getId(), ProjectStatus.INICIADO);
        service.changeStatus(response.getId(), ProjectStatus.PLANEJADO);
        service.delete(response.getId());
        assertTrue(projects.values.isEmpty());
    }

    @Test
    public void shouldPaginateAndFilterByRisk() {
        service.create(validRequest());
        ProjectWriteRequest high = validRequest();
        high.setName("Projeto alto");
        high.setTotalBudget(new BigDecimal("600000.00"));
        service.create(high);
        ProjectFilter filter = new ProjectFilter();
        filter.setRisk(RiskLevel.ALTO);
        PageResponse<ProjectResponse> page = service.search(filter, 0, 1);
        assertEquals(1, page.getContent().size());
        assertEquals(1L, page.getTotalElements());
        assertEquals("Projeto alto", page.getContent().get(0).getName());
    }

    private ProjectWriteRequest validRequest() {
        ProjectWriteRequest request = new ProjectWriteRequest();
        request.setName("Projeto exemplo");
        request.setStartDate("2024-01-01");
        request.setPlannedEndDate("2024-03-01");
        request.setTotalBudget(new BigDecimal("50000.00"));
        request.setDescription("Descricao do projeto");
        request.setManagerId(2L);
        request.setMemberIds(Collections.singletonList(1L));
        return request;
    }

    private static class FixedClock implements ClockProvider {
        public java.util.Date today() {
            return TestData.date("2024-06-30");
        }
    }

    static class FakeMemberGateway implements MemberGateway {
        private final Map<Long, Member> values = new LinkedHashMap<Long, Member>();
        void add(Member member) { values.put(member.getId(), member); }
        public Member save(Member member) { return member; }
        public Member findById(Long id) { return values.get(id); }
        public Member findByIdForUpdate(Long id) { return values.get(id); }
        public List<Member> findAll() { return new ArrayList<Member>(values.values()); }
    }

    static class FakeProjectRepository implements ProjectRepository {
        private final Map<Long, Project> values = new LinkedHashMap<Long, Project>();
        private final Map<Long, Long> activeCounts = new LinkedHashMap<Long, Long>();
        private long sequence = 1L;

        public Project save(Project project) {
            if (project.getId() == null) {
                TestData.setProjectId(project, sequence++);
            }
            values.put(project.getId(), project);
            return project;
        }
        public Project findById(Long id) { return values.get(id); }
        public List<Project> search(ProjectFilter filter) { return new ArrayList<Project>(values.values()); }
        public List<Project> findAll() { return new ArrayList<Project>(values.values()); }
        public long countActiveProjectsForMember(Long memberId, Long excludedProjectId) {
            Long configured = activeCounts.get(memberId);
            if (configured != null) { return configured; }
            long count = 0L;
            for (Project project : values.values()) {
                if (excludedProjectId != null && excludedProjectId.equals(project.getId())) { continue; }
                if (project.getStatus().isActive()) {
                    for (Member member : project.getMembers()) {
                        if (memberId.equals(member.getId())) { count++; break; }
                    }
                }
            }
            return count;
        }
        public void delete(Project project) { values.remove(project.getId()); }
    }
}
