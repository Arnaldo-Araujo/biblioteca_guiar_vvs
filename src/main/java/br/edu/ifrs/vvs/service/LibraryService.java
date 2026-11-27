package br.edu.ifrs.vvs.service;

import br.edu.ifrs.vvs.model.Book;
import br.edu.ifrs.vvs.model.Loan;
import br.edu.ifrs.vvs.model.Message;
import br.edu.ifrs.vvs.model.User;
import br.edu.ifrs.vvs.repository.BookRepository;
import br.edu.ifrs.vvs.repository.LoanRepository;
import br.edu.ifrs.vvs.repository.MessageRepository;
import br.edu.ifrs.vvs.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.time.LocalDate;
import java.time.LocalDateTime;

@ApplicationScoped
public class LibraryService {

    @Inject
    BookRepository bookRepository;

    @Inject
    UserRepository userRepository;

    @Inject
    LoanRepository loanRepository;

    @Inject
    MessageRepository messageRepository;

    public boolean isCpfValido(String cpf) {
        if (cpf == null) {
            return false;
        }
        String digits = cpf.replaceAll("\\D", "");
        if (digits.length() != 11 || digits.chars().distinct().count() == 1) {
            return false;
        }
        return true;
    }

    public void validarPermissaoAdmin(String role) {
        if (!"ADMIN".equalsIgnoreCase(role) && !"SUPERADMIN".equalsIgnoreCase(role)) {
            throw new WebApplicationException("Acesso restrito a administradores", Response.Status.FORBIDDEN);
        }
    }

    public void validarPermissaoSuperAdmin(String role) {
        if (!"SUPERADMIN".equalsIgnoreCase(role)) {
            throw new WebApplicationException("Acesso restrito ao Super Administrador", Response.Status.FORBIDDEN);
        }
    }

    @Transactional
    public User criarUsuario(User user) {
        if (user == null || user.nome == null || user.nome.isBlank() || !isCpfValido(user.cpf)) {
            throw new WebApplicationException("Dados do usuario ou CPF invalidos", Response.Status.BAD_REQUEST);
        }
        if (user.role == null || user.role.isBlank()) {
            user.role = "LEITOR";
        }
        userRepository.persist(user);
        return user;
    }

    @Transactional
    public User promoverParaAdmin(Long userId, String requesterRole) {
        validarPermissaoSuperAdmin(requesterRole);
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new WebApplicationException("Usuario nao encontrado", Response.Status.NOT_FOUND);
        }
        user.role = "ADMIN";
        return user;
    }

    @Transactional
    public Book cadastrarLivro(Book book, String requesterRole) {
        validarPermissaoAdmin(requesterRole);
        if (book == null || book.title == null || book.title.isBlank() || book.totalQuantity <= 0) {
            throw new WebApplicationException("Dados do livro invalidos", Response.Status.BAD_REQUEST);
        }
        if (book.availableQuantity <= 0 || book.availableQuantity > book.totalQuantity) {
            book.availableQuantity = book.totalQuantity;
        }
        bookRepository.persist(book);
        return book;
    }

    @Transactional
    public void removerLivro(Long bookId, String requesterRole) {
        validarPermissaoAdmin(requesterRole);
        Book book = bookRepository.findById(bookId);
        if (book == null) {
            throw new WebApplicationException("Livro nao encontrado", Response.Status.NOT_FOUND);
        }
        bookRepository.delete(book);
    }

    @Transactional
    public Loan solicitarEmprestimo(Long userId, Long bookId) {
        User user = userRepository.findById(userId);
        Book book = bookRepository.findById(bookId);
        if (user == null || book == null) {
            throw new WebApplicationException("Usuario ou livro nao encontrado", Response.Status.NOT_FOUND);
        }
        if (book.availableQuantity <= 0) {
            throw new WebApplicationException("Livro sem exemplares disponiveis no estoque", Response.Status.BAD_REQUEST);
        }
        Loan loan = new Loan();
        loan.user = user;
        loan.book = book;
        loan.requestDate = LocalDate.now();
        loan.status = "PENDING";
        loanRepository.persist(loan);
        return loan;
    }

    @Transactional
    public Loan aprovarEmprestimo(Long loanId, String requesterRole) {
        validarPermissaoAdmin(requesterRole);
        Loan loan = loanRepository.findById(loanId);
        if (loan == null) {
            throw new WebApplicationException("Emprestimo nao encontrado", Response.Status.NOT_FOUND);
        }
        if (!"PENDING".equals(loan.status)) {
            throw new WebApplicationException("Apenas emprestimos pendentes podem ser aprovados", Response.Status.BAD_REQUEST);
        }
        if (loan.book.availableQuantity <= 0) {
            throw new WebApplicationException("Estoque esgotado para este livro", Response.Status.BAD_REQUEST);
        }
        loan.book.availableQuantity -= 1;
        loan.status = "APPROVED";
        loan.returnDate = LocalDate.now().plusDays(14);
        return loan;
    }

    @Transactional
    public Loan devolverEmprestimo(Long loanId, String requesterRole) {
        validarPermissaoAdmin(requesterRole);
        Loan loan = loanRepository.findById(loanId);
        if (loan == null) {
            throw new WebApplicationException("Emprestimo nao encontrado", Response.Status.NOT_FOUND);
        }
        if (!"APPROVED".equals(loan.status)) {
            throw new WebApplicationException("Emprestimo nao esta ativo para devolucao", Response.Status.BAD_REQUEST);
        }
        if (loan.book.availableQuantity < loan.book.totalQuantity) {
            loan.book.availableQuantity += 1;
        }
        loan.status = "RETURNED";
        loan.returnDate = LocalDate.now();
        return loan;
    }

    @Transactional
    public Message enviarMensagem(Long senderId, String content) {
        if (content == null || content.isBlank()) {
            throw new WebApplicationException("Mensagem vazia", Response.Status.BAD_REQUEST);
        }
        User sender = userRepository.findById(senderId);
        if (sender == null) {
            throw new WebApplicationException("Remetente nao encontrado", Response.Status.NOT_FOUND);
        }
        Message msg = new Message();
        msg.sender = sender;
        // Sanitiza tags HTML/script para evitar XSS no chat
        msg.content = content.replace("<", "&lt;").replace(">", "&gt;");
        msg.timestamp = LocalDateTime.now();
        msg.read = false;
        messageRepository.persist(msg);
        return msg;
    }
}
