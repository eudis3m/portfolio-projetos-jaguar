package br.com.portfolio.business;

import java.util.Date;
import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class SystemClockProvider implements ClockProvider {
    public Date today() {
        return new Date();
    }
}

