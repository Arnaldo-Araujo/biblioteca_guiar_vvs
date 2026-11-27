package br.edu.ifrs.vvs.resource;

import br.edu.ifrs.vvs.model.Loan;
import br.edu.ifrs.vvs.repository.LoanRepository;
import br.edu.ifrs.vvs.service.LibraryService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;

@Path("/loans")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LoanResource {

    @Inject
    LoanRepository loanRepository;

    @Inject
    LibraryService libraryService;

    @GET
    public List<Loan> getAll() {
        return loanRepository.listAll();
    }

    @GET
    @Path("/user/{userId}")
    public List<Loan> getByUser(@PathParam("userId") Long userId) {
        return loanRepository.findByUserId(userId);
    }

    @POST
    public Response create(Map<String, Long> payload) {
        Long userId = payload.get("userId");
        Long bookId = payload.get("bookId");
        Loan loan = libraryService.solicitarEmprestimo(userId, bookId);
        return Response.status(Response.Status.CREATED).entity(loan).build();
    }

    @PUT
    @Path("/{id}/approve")
    public Loan approve(@PathParam("id") Long id,
                        @HeaderParam("X-User-Role") @DefaultValue("ADMIN") String role) {
        return libraryService.aprovarEmprestimo(id, role);
    }

    @PUT
    @Path("/{id}/return")
    public Loan returnLoan(@PathParam("id") Long id,
                           @HeaderParam("X-User-Role") @DefaultValue("ADMIN") String role) {
        return libraryService.devolverEmprestimo(id, role);
    }
}
