package br.com.portfolio.api;

import br.com.portfolio.api.error.BusinessExceptionMapper;
import br.com.portfolio.api.error.ConstraintViolationExceptionMapper;
import br.com.portfolio.api.error.GenericExceptionMapper;
import br.com.portfolio.api.error.WebApplicationExceptionMapper;
import java.util.HashSet;
import java.util.Set;
import javax.ws.rs.core.Application;

public class RestApplication extends Application {
    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> classes = new HashSet<Class<?>>();
        classes.add(ProjectResource.class);
        classes.add(MockMemberResource.class);
        classes.add(PortfolioReportResource.class);
        classes.add(OpenApiResource.class);
        classes.add(BusinessExceptionMapper.class);
        classes.add(ConstraintViolationExceptionMapper.class);
        classes.add(GenericExceptionMapper.class);
        classes.add(WebApplicationExceptionMapper.class);
        return classes;
    }
}
