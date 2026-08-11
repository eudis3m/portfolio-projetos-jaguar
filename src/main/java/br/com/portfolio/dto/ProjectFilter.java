package br.com.portfolio.dto;

import br.com.portfolio.domain.ProjectStatus;
import br.com.portfolio.domain.RiskLevel;
import java.util.Date;

public class ProjectFilter {
    private String name;
    private ProjectStatus status;
    private RiskLevel risk;
    private Long managerId;
    private Date startFrom;
    private Date startTo;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public ProjectStatus getStatus() { return status; }
    public void setStatus(ProjectStatus status) { this.status = status; }
    public RiskLevel getRisk() { return risk; }
    public void setRisk(RiskLevel risk) { this.risk = risk; }
    public Long getManagerId() { return managerId; }
    public void setManagerId(Long managerId) { this.managerId = managerId; }
    public Date getStartFrom() { return startFrom; }
    public void setStartFrom(Date startFrom) { this.startFrom = startFrom; }
    public Date getStartTo() { return startTo; }
    public void setStartTo(Date startTo) { this.startTo = startTo; }
}

