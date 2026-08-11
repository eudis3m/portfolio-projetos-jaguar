package br.com.portfolio.api.error;

import br.com.portfolio.dto.ApiError;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class GenericExceptionMapper implements ExceptionMapper<Throwable> {
    private static final Logger LOGGER = Logger.getLogger(GenericExceptionMapper.class.getName());

    public Response toResponse(Throwable exception) {
        LOGGER.log(Level.SEVERE, "Erro nao tratado na API", exception);
        return Response.status(500)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ApiError(500, "INTERNAL_ERROR", "Ocorreu um erro interno inesperado."))
                .build();
    }
}

