package br.edu.ifrs.vvs.model;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "loans")
public class Loan extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne
    public User user;

    @ManyToOne
    public Book book;

    public LocalDate requestDate;
    public LocalDate returnDate;

    // Status: PENDING, APPROVED, RETURNED, REJECTED
    public String status;

    public Loan() {
    }
}
