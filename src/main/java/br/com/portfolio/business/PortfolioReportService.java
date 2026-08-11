package br.com.portfolio.business;

import br.com.portfolio.domain.Member;
import br.com.portfolio.domain.Project;
import br.com.portfolio.domain.ProjectStatus;
import br.com.portfolio.dto.PortfolioReportResponse;
import br.com.portfolio.persistence.ProjectRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.EnumMap;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import javax.ejb.Stateless;
import javax.inject.Inject;

@Stateless
public class PortfolioReportService {
    private static final long MILLIS_PER_DAY = 24L * 60L * 60L * 1000L;
    @Inject
    private ProjectRepository repository;

    public PortfolioReportService() {
    }

    public PortfolioReportService(ProjectRepository repository) {
        this.repository = repository;
    }

    public PortfolioReportResponse generate() {
        Map<ProjectStatus, Long> counts = new EnumMap<ProjectStatus, Long>(ProjectStatus.class);
        Map<ProjectStatus, BigDecimal> budgets = new EnumMap<ProjectStatus, BigDecimal>(ProjectStatus.class);
        for (ProjectStatus status : ProjectStatus.values()) {
            counts.put(status, 0L);
            budgets.put(status, BigDecimal.ZERO.setScale(2));
        }

        Set<Long> uniqueMemberIds = new HashSet<Long>();
        long totalClosedDays = 0L;
        long closedWithDuration = 0L;
        for (Project project : repository.findAll()) {
            ProjectStatus status = project.getStatus();
            counts.put(status, counts.get(status) + 1L);
            budgets.put(status, budgets.get(status).add(project.getTotalBudget()));
            for (Member member : project.getMembers()) {
                if (member.getId() != null) {
                    uniqueMemberIds.add(member.getId());
                }
            }
            Date end = project.getActualEndDate();
            if (status == ProjectStatus.ENCERRADO && end != null) {
                totalClosedDays += Math.max(0L, calendarDay(end) - calendarDay(project.getStartDate()));
                closedWithDuration++;
            }
        }

        BigDecimal average = closedWithDuration == 0L
                ? BigDecimal.ZERO.setScale(2)
                : new BigDecimal(totalClosedDays).divide(new BigDecimal(closedWithDuration), 2, RoundingMode.HALF_UP);
        PortfolioReportResponse response = new PortfolioReportResponse();
        response.setProjectCountByStatus(counts);
        response.setTotalBudgetByStatus(budgets);
        response.setAverageDurationDaysOfClosedProjects(average);
        response.setUniqueAllocatedMembers(uniqueMemberIds.size());
        return response;
    }

    private long calendarDay(Date value) {
        Calendar local = Calendar.getInstance();
        local.setTime(value);
        Calendar utc = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utc.clear();
        utc.set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH));
        return utc.getTimeInMillis() / MILLIS_PER_DAY;
    }
}
