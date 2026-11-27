package br.edu.ifrs.vvs.repository;

import br.edu.ifrs.vvs.model.Book;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class BookRepository implements PanacheRepository<Book> {

    public List<Book> searchByTitle(String term) {
        if (term == null || term.isBlank()) {
            return listAll();
        }
        return list("lower(title) like ?1", "%" + term.toLowerCase() + "%");
    }
}
