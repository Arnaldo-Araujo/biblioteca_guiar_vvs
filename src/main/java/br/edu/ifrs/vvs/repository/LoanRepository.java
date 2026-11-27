package br.edu.ifrs.vvs.repository;

import br.edu.ifrs.vvs.model.Loan;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class LoanRepository implements PanacheRepository<Loan> {

    public List<Loan> findByUserId(Long userId) {
        return list("user.id", userId);
    }
}
