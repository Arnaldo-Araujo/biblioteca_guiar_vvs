package br.edu.ifrs.vvs.resource;

import br.edu.ifrs.vvs.model.User;
import br.edu.ifrs.vvs.repository.UserRepository;
import br.edu.ifrs.vvs.service.LibraryService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {

    @Inject
    UserRepository userRepository;

    @Inject
    LibraryService libraryService;

    @GET
    public List<User> getAll() {
        return userRepository.listAll();
    }

    @GET
    @Path("/{id}")
    public User getById(@PathParam("id") Long id) {
        User user = userRepository.findById(id);
        if (user == null) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
        return user;
    }

    @POST
    public Response create(User user) {
        User created = libraryService.criarUsuario(user);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}/promote")
    public User promote(@PathParam("id") Long id,
                        @HeaderParam("X-User-Role") @DefaultValue("LEITOR") String role) {
        return libraryService.promoverParaAdmin(id, role);
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        User user = userRepository.findById(id);
        if (user == null) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
        userRepository.delete(user);
        return Response.noContent().build();
    }
}
