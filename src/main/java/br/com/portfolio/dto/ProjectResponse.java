package br.com.portfolio.dto;

import br.com.portfolio.domain.ProjectStatus;
import br.com.portfolio.domain.RiskLevel;
import java.math.BigDecimal;
import java.util.List;

public class ProjectResponse {
    private Long id;
    private String name;
    private String startDate;
    private String plannedEndDate;
    private String actualEndDate;
    private BigDecimal totalBudget;
    private String description;
    private MemberResponse manager;
    private ProjectStatus status;
    private RiskLevel risk;
    private List<MemberResponse> members;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public String getPlannedEndDate() { return plannedEndDate; }
    public void setPlannedEndDate(String plannedEndDate) { this.plannedEndDate = plannedEndDate; }
    public String getActualEndDate() { return actualEndDate; }
    public void setActualEndDate(String actualEndDate) { this.actualEndDate = actualEndDate; }
    public BigDecimal getTotalBudget() { return totalBudget; }
    public void setTotalBudget(BigDecimal totalBudget) { this.totalBudget = totalBudget; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public MemberResponse getManager() { return manager; }
    public void setManager(MemberResponse manager) { this.manager = manager; }
    public ProjectStatus getStatus() { return status; }
    public void setStatus(ProjectStatus status) { this.status = status; }
    public RiskLevel getRisk() { return risk; }
    public void setRisk(RiskLevel risk) { this.risk = risk; }
    public List<MemberResponse> getMembers() { return members; }
    public void setMembers(List<MemberResponse> members) { this.members = members; }
}

