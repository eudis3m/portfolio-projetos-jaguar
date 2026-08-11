package br.com.portfolio.api;

import br.com.portfolio.business.MemberService;
import br.com.portfolio.dto.MemberRequest;
import br.com.portfolio.dto.MemberResponse;
import java.net.URI;
import java.util.List;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

@Path("/mock/members")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class MockMemberResource {
    @Inject
    private MemberService service;

    @Context
    private UriInfo uriInfo;

    @POST
    public Response create(MemberRequest request) {
        MemberResponse created = service.create(request);
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(created.getId())).build();
        return Response.created(location).entity(created).build();
    }

    @GET
    public List<MemberResponse> findAll() {
        return service.findAll();
    }

    @GET
    @Path("/{id}")
    public MemberResponse findById(@PathParam("id") Long id) {
        return service.findById(id);
    }
}

