package br.com.portfolio.api.error;

import br.com.portfolio.business.exception.BusinessException;
import br.com.portfolio.dto.ApiError;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class BusinessExceptionMapper implements ExceptionMapper<BusinessException> {
    public Response toResponse(BusinessException exception) {
        return Response.status(exception.getHttpStatus())
                .type(MediaType.APPLICATION_JSON)
                .entity(new ApiError(exception.getHttpStatus(), exception.getCode(), exception.getMessage()))
                .build();
    }
}

