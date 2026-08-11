package br.com.portfolio.domain;

import br.com.portfolio.business.exception.ValidationException;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RiskCalculator {
    private static final BigDecimal LOW_BUDGET_LIMIT = new BigDecimal("100000.00");
    private static final BigDecimal HIGH_BUDGET_LIMIT = new BigDecimal("500000.00");

    public RiskLevel calculate(BigDecimal budget, Date startDate, Date plannedEndDate) {
        if (budget == null || startDate == null || plannedEndDate == null) {
            throw new ValidationException("RISK_INPUT_REQUIRED", "Orcamento e datas sao obrigatorios para calcular o risco.");
        }
        if (budget.signum() < 0 || plannedEndDate.before(startDate)) {
            throw new ValidationException("INVALID_PROJECT_DATA", "Orcamento e periodo do projeto devem ser validos.");
        }

        Date threeMonths = addMonths(startDate, 3);
        Date sixMonths = addMonths(startDate, 6);

        if (budget.compareTo(HIGH_BUDGET_LIMIT) > 0 || plannedEndDate.after(sixMonths)) {
            return RiskLevel.ALTO;
        }
        if (budget.compareTo(LOW_BUDGET_LIMIT) <= 0 && !plannedEndDate.after(threeMonths)) {
            return RiskLevel.BAIXO;
        }
        return RiskLevel.MEDIO;
    }

    private Date addMonths(Date source, int months) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(source);
        calendar.add(Calendar.MONTH, months);
        return calendar.getTime();
    }
}

