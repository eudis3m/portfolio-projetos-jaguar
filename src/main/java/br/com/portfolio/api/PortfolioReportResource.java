package br.com.portfolio.api;

import br.com.portfolio.business.PortfolioReportService;
import br.com.portfolio.dto.PortfolioReportResponse;
import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Path("/reports/summary")
@Produces(MediaType.APPLICATION_JSON)
public class PortfolioReportResource {
    @Inject
    private PortfolioReportService service;

    @GET
    public PortfolioReportResponse generate() {
        return service.generate();
    }
}

