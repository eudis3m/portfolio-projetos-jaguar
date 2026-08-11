package br.com.portfolio.api;

import br.com.portfolio.business.ProjectMapper;
import br.com.portfolio.business.ProjectService;
import br.com.portfolio.business.exception.ValidationException;
import br.com.portfolio.domain.ProjectStatus;
import br.com.portfolio.domain.RiskLevel;
import br.com.portfolio.dto.PageResponse;
import br.com.portfolio.dto.ProjectFilter;
import br.com.portfolio.dto.ProjectResponse;
import br.com.portfolio.dto.ProjectWriteRequest;
import br.com.portfolio.dto.StatusChangeRequest;
import br.com.portfolio.dto.TeamUpdateRequest;
import java.net.URI;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.core.Context;

@Path("/projects")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ProjectResource {
    @Inject
    private ProjectService service;

    @Inject
    private ProjectMapper mapper;

    @Context
    private UriInfo uriInfo;

    @POST
    public Response create(ProjectWriteRequest request) {
        ProjectResponse created = service.create(request);
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(created.getId())).build();
        return Response.created(location).entity(created).build();
    }

    @GET
    public PageResponse<ProjectResponse> search(@QueryParam("page") Integer page,
                                                @QueryParam("size") Integer size,
                                                @QueryParam("name") String name,
                                                @QueryParam("status") String status,
                                                @QueryParam("risk") String risk,
                                                @QueryParam("managerId") Long managerId,
                                                @QueryParam("startFrom") String startFrom,
                                                @QueryParam("startTo") String startTo) {
        ProjectFilter filter = new ProjectFilter();
        filter.setName(name);
        filter.setStatus(parseStatus(status));
        filter.setRisk(parseRisk(risk));
        filter.setManagerId(managerId);
        filter.setStartFrom(mapper.parseDate(startFrom, "startFrom"));
        filter.setStartTo(mapper.parseDate(startTo, "startTo"));
        return service.search(filter, page == null ? 0 : page, size == null ? 20 : size);
    }

    @GET
    @Path("/{id}")
    public ProjectResponse findById(@PathParam("id") Long id) {
        return service.findById(id);
    }

    @PUT
    @Path("/{id}")
    public ProjectResponse update(@PathParam("id") Long id, ProjectWriteRequest request) {
        return service.update(id, request);
    }

    @PUT
    @Path("/{id}/status")
    public ProjectResponse changeStatus(@PathParam("id") Long id, StatusChangeRequest request) {
        return service.changeStatus(id, request == null ? null : request.getStatus());
    }

    @PUT
    @Path("/{id}/members")
    public ProjectResponse replaceMembers(@PathParam("id") Long id, TeamUpdateRequest request) {
        return service.replaceMembers(id, request == null ? null : request.getMemberIds());
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        service.delete(id);
        return Response.noContent().build();
    }

    private ProjectStatus parseStatus(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return ProjectStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new ValidationException("INVALID_STATUS", "Filtro de status invalido.");
        }
    }

    private RiskLevel parseRisk(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return RiskLevel.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new ValidationException("INVALID_RISK", "Filtro de risco invalido.");
        }
    }
}

