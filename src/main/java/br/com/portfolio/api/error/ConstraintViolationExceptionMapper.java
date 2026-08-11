package br.com.portfolio.api.error;

import br.com.portfolio.dto.ApiError;
import javax.validation.ConstraintViolationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class ConstraintViolationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {
    public Response toResponse(ConstraintViolationException exception) {
        return Response.status(422)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ApiError(422, "BEAN_VALIDATION", "Dados enviados violam restricoes de validacao."))
                .build();
    }
}

