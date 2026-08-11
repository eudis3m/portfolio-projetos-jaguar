package br.com.portfolio.dto;

import br.com.portfolio.domain.ProjectStatus;
import java.math.BigDecimal;
import java.util.Map;

public class PortfolioReportResponse {
    private Map<ProjectStatus, Long> projectCountByStatus;
    private Map<ProjectStatus, BigDecimal> totalBudgetByStatus;
    private BigDecimal averageDurationDaysOfClosedProjects;
    private long uniqueAllocatedMembers;

    public Map<ProjectStatus, Long> getProjectCountByStatus() { return projectCountByStatus; }
    public void setProjectCountByStatus(Map<ProjectStatus, Long> value) { this.projectCountByStatus = value; }
    public Map<ProjectStatus, BigDecimal> getTotalBudgetByStatus() { return totalBudgetByStatus; }
    public void setTotalBudgetByStatus(Map<ProjectStatus, BigDecimal> value) { this.totalBudgetByStatus = value; }
    public BigDecimal getAverageDurationDaysOfClosedProjects() { return averageDurationDaysOfClosedProjects; }
    public void setAverageDurationDaysOfClosedProjects(BigDecimal value) { this.averageDurationDaysOfClosedProjects = value; }
    public long getUniqueAllocatedMembers() { return uniqueAllocatedMembers; }
    public void setUniqueAllocatedMembers(long value) { this.uniqueAllocatedMembers = value; }
}

