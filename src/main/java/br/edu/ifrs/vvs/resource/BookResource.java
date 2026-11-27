package br.edu.ifrs.vvs.resource;

import br.edu.ifrs.vvs.model.Book;
import br.edu.ifrs.vvs.repository.BookRepository;
import br.edu.ifrs.vvs.service.LibraryService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/books")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookResource {

    @Inject
    BookRepository bookRepository;

    @Inject
    LibraryService libraryService;

    @GET
    public List<Book> getAll(@QueryParam("q") String query) {
        return bookRepository.searchByTitle(query);
    }

    @GET
    @Path("/{id}")
    public Book getById(@PathParam("id") Long id) {
        Book book = bookRepository.findById(id);
        if (book == null) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
        return book;
    }

    @POST
    public Response create(Book book, @HeaderParam("X-User-Role") @DefaultValue("ADMIN") String role) {
        Book created = libraryService.cadastrarLivro(book, role);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Book update(@PathParam("id") Long id, Book updatedBook,
                       @HeaderParam("X-User-Role") @DefaultValue("ADMIN") String role) {
        libraryService.validarPermissaoAdmin(role);
        Book book = bookRepository.findById(id);
        if (book == null) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
        book.title = updatedBook.title;
        book.author = updatedBook.author;
        book.description = updatedBook.description;
        book.coverUrl = updatedBook.coverUrl;
        book.totalQuantity = updatedBook.totalQuantity;
        book.availableQuantity = updatedBook.availableQuantity;
        book.active = updatedBook.active;
        return book;
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id,
                           @HeaderParam("X-User-Role") @DefaultValue("ADMIN") String role) {
        libraryService.removerLivro(id, role);
        return Response.noContent().build();
    }
}
