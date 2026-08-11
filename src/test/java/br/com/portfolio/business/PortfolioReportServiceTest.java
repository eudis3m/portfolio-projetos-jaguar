package br.com.portfolio.business;

import static br.com.portfolio.TestData.date;
import static br.com.portfolio.TestData.member;
import static org.junit.Assert.assertEquals;

import br.com.portfolio.TestData;
import br.com.portfolio.domain.Member;
import br.com.portfolio.domain.Project;
import br.com.portfolio.domain.ProjectStatus;
import br.com.portfolio.dto.PortfolioReportResponse;
import br.com.portfolio.dto.ProjectFilter;
import br.com.portfolio.persistence.ProjectRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import org.junit.Test;

public class PortfolioReportServiceTest {
    @Test
    public void shouldGenerateAllSummaryIndicators() {
        Member first = member(1, "Ana", "funcionario");
        Member second = member(2, "Bia", "funcionario");
        Project closed = project(1, "Encerrado", new BigDecimal("100.00"), first, second);
        for (int index = 1; index <= ProjectStatus.ENCERRADO.ordinal(); index++) {
            closed.transitionTo(ProjectStatus.values()[index], date("2024-01-11"));
        }
        Project cancelled = project(2, "Cancelado", new BigDecimal("50.00"), first);
        cancelled.transitionTo(ProjectStatus.CANCELADO, date("2024-01-02"));

        PortfolioReportResponse response = new PortfolioReportService(new ListRepository(closed, cancelled)).generate();
        assertEquals(Long.valueOf(1L), response.getProjectCountByStatus().get(ProjectStatus.ENCERRADO));
        assertEquals(new BigDecimal("100.00"), response.getTotalBudgetByStatus().get(ProjectStatus.ENCERRADO));
        assertEquals(new BigDecimal("10.00"), response.getAverageDurationDaysOfClosedProjects());
        assertEquals(2L, response.getUniqueAllocatedMembers());
    }

    private Project project(long id, String name, BigDecimal budget, Member... members) {
        Project project = new Project(name, date("2024-01-01"), date("2024-02-01"), null, budget,
                "Descricao", members[0], new LinkedHashSet<Member>(Arrays.asList(members)));
        TestData.setProjectId(project, id);
        return project;
    }

    private static class ListRepository implements ProjectRepository {
        private final List<Project> projects;
        private ListRepository(Project... projects) { this.projects = Arrays.asList(projects); }
        public Project save(Project project) { return project; }
        public Project findById(Long id) { return null; }
        public List<Project> search(ProjectFilter filter) { return new ArrayList<Project>(projects); }
        public List<Project> findAll() { return new ArrayList<Project>(projects); }
        public long countActiveProjectsForMember(Long memberId, Long excludedProjectId) { return 0; }
        public void delete(Project project) { }
    }
}
