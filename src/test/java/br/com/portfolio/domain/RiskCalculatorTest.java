package br.com.portfolio.domain;

import static br.com.portfolio.TestData.date;
import static org.junit.Assert.assertEquals;

import java.math.BigDecimal;
import org.junit.Test;

public class RiskCalculatorTest {
    private final RiskCalculator calculator = new RiskCalculator();

    @Test
    public void shouldCalculateLowRiskAtInclusiveLimits() {
        assertEquals(RiskLevel.BAIXO,
                calculator.calculate(new BigDecimal("100000.00"), date("2024-01-01"), date("2024-04-01")));
    }

    @Test
    public void shouldCalculateMediumRiskByBudget() {
        assertEquals(RiskLevel.MEDIO,
                calculator.calculate(new BigDecimal("100000.01"), date("2024-01-01"), date("2024-03-01")));
    }

    @Test
    public void shouldCalculateMediumRiskByDuration() {
        assertEquals(RiskLevel.MEDIO,
                calculator.calculate(new BigDecimal("50000.00"), date("2024-01-01"), date("2024-05-01")));
    }

    @Test
    public void shouldCalculateHighRiskByBudget() {
        assertEquals(RiskLevel.ALTO,
                calculator.calculate(new BigDecimal("500000.01"), date("2024-01-01"), date("2024-02-01")));
    }

    @Test
    public void shouldCalculateHighRiskByDuration() {
        assertEquals(RiskLevel.ALTO,
                calculator.calculate(new BigDecimal("1000.00"), date("2024-01-01"), date("2024-07-02")));
    }
}

