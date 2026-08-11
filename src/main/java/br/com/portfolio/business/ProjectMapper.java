package br.com.portfolio.business;

import br.com.portfolio.business.exception.ValidationException;
import br.com.portfolio.domain.Member;
import br.com.portfolio.domain.Project;
import br.com.portfolio.domain.RiskCalculator;
import br.com.portfolio.dto.MemberResponse;
import br.com.portfolio.dto.ProjectResponse;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ProjectMapper {
    private RiskCalculator riskCalculator;

    public ProjectMapper() {
    }

    @Inject
    public ProjectMapper(RiskCalculator riskCalculator) {
        this.riskCalculator = riskCalculator;
    }

    public ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setId(project.getId());
        response.setName(project.getName());
        response.setStartDate(format(project.getStartDate()));
        response.setPlannedEndDate(format(project.getPlannedEndDate()));
        response.setActualEndDate(format(project.getActualEndDate()));
        response.setTotalBudget(project.getTotalBudget());
        response.setDescription(project.getDescription());
        response.setManager(toMemberResponse(project.getManager()));
        response.setStatus(project.getStatus());
        response.setRisk(riskCalculator.calculate(project.getTotalBudget(), project.getStartDate(), project.getPlannedEndDate()));
        List<MemberResponse> members = new ArrayList<MemberResponse>();
        for (Member member : project.getMembers()) {
            members.add(toMemberResponse(member));
        }
        response.setMembers(members);
        return response;
    }

    public MemberResponse toMemberResponse(Member member) {
        return new MemberResponse(member.getId(), member.getName(), member.getAttribution());
    }

    public Date parseRequiredDate(String value, String field) {
        Date parsed = parseDate(value, field);
        if (parsed == null) {
            throw new ValidationException("REQUIRED_FIELD", "O campo " + field + " e obrigatorio.");
        }
        return parsed;
    }

    public Date parseDate(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        format.setLenient(false);
        try {
            return format.parse(value);
        } catch (ParseException exception) {
            throw new ValidationException("INVALID_DATE", "O campo " + field + " deve usar o formato yyyy-MM-dd.");
        }
    }

    public String format(Date value) {
        return value == null ? null : new SimpleDateFormat("yyyy-MM-dd").format(value);
    }
}

