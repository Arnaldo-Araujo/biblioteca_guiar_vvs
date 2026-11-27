package br.edu.ifrs.vvs.resource;

import br.edu.ifrs.vvs.model.Message;
import br.edu.ifrs.vvs.repository.MessageRepository;
import br.edu.ifrs.vvs.service.LibraryService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;

@Path("/messages")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MessageResource {

    @Inject
    MessageRepository messageRepository;

    @Inject
    LibraryService libraryService;

    @GET
    public List<Message> getAll() {
        return messageRepository.listAll();
    }

    @POST
    public Response create(Map<String, String> payload) {
        Long senderId = Long.valueOf(payload.get("senderId"));
        String content = payload.get("content");
        Message msg = libraryService.enviarMensagem(senderId, content);
        return Response.status(Response.Status.CREATED).entity(msg).build();
    }
}
