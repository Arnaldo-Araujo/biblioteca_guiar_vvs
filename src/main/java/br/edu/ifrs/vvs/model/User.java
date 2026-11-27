package br.edu.ifrs.vvs.model;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "users")
public class User extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @NotBlank
    public String nome;

    @Email
    @NotBlank
    public String email;

    @NotBlank
    public String cpf;

    public String telefone;
    public String endereco;

    // Perfis suportados: LEITOR, ADMIN, SUPERADMIN
    public String role = "LEITOR";

    public User() {
    }

    public User(String nome, String email, String cpf, String role) {
        this.nome = nome;
        this.email = email;
        this.cpf = cpf;
        this.role = role;
    }
}
