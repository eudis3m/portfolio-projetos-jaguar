package br.com.portfolio.domain;

import static br.com.portfolio.TestData.date;
import static br.com.portfolio.TestData.member;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import br.com.portfolio.business.exception.ConflictException;
import java.math.BigDecimal;
import java.util.Collections;
import org.junit.Test;

public class ProjectRulesTest {
    @Test
    public void shouldAllowOnlySequentialTransitionsAndCancellation() {
        assertTrue(ProjectStatus.EM_ANALISE.canTransitionTo(ProjectStatus.ANALISE_REALIZADA));
        assertFalse(ProjectStatus.EM_ANALISE.canTransitionTo(ProjectStatus.ANALISE_APROVADA));
        assertTrue(ProjectStatus.EM_ANALISE.canTransitionTo(ProjectStatus.CANCELADO));
        assertFalse(ProjectStatus.CANCELADO.canTransitionTo(ProjectStatus.EM_ANALISE));
    }

    @Test(expected = ConflictException.class)
    public void shouldRejectSkippedStatus() {
        project().transitionTo(ProjectStatus.INICIADO, date("2024-01-02"));
    }

    @Test
    public void shouldSetActualEndDateWhenClosed() {
        Project project = project();
        advanceUntil(project, ProjectStatus.ENCERRADO);
        assertEquals(date("2024-06-30"), project.getActualEndDate());
    }

    @Test(expected = ConflictException.class)
    public void shouldBlockDeletionWhenStarted() {
        Project project = project();
        advanceUntil(project, ProjectStatus.INICIADO);
        project.assertCanBeDeleted();
    }

    @Test
    public void shouldRecognizeEmployeeIgnoringAccentAndCase() {
        assertTrue(member(1, "Ana", "Funcionário").isEmployee());
        assertTrue(member(2, "Bia", "FUNCIONARIO").isEmployee());
        assertFalse(member(3, "Caio", "Gerente").isEmployee());
    }

    private Project project() {
        Member employee = member(1, "Ana", "funcionario");
        return new Project("Projeto", date("2024-01-01"), date("2024-06-01"), null,
                new BigDecimal("1000.00"), "Descricao", employee, Collections.singleton(employee));
    }

    private void advanceUntil(Project project, ProjectStatus target) {
        ProjectStatus[] sequence = ProjectStatus.values();
        for (int index = 1; index <= target.ordinal(); index++) {
            project.transitionTo(sequence[index], date("2024-06-30"));
        }
    }
}

