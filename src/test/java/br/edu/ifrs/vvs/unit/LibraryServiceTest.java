package br.edu.ifrs.vvs.unit;

import br.edu.ifrs.vvs.model.Book;
import br.edu.ifrs.vvs.model.Loan;
import br.edu.ifrs.vvs.model.Message;
import br.edu.ifrs.vvs.model.User;
import br.edu.ifrs.vvs.repository.BookRepository;
import br.edu.ifrs.vvs.repository.LoanRepository;
import br.edu.ifrs.vvs.repository.MessageRepository;
import br.edu.ifrs.vvs.repository.UserRepository;
import br.edu.ifrs.vvs.service.LibraryService;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibraryServiceTest {

    @Mock
    BookRepository bookRepository;

    @Mock
    UserRepository userRepository;

    @Mock
    LoanRepository loanRepository;

    @Mock
    MessageRepository messageRepository;

    @InjectMocks
    LibraryService libraryService;

    @Test
    void deveValidarCpfCorretoERejeitarInvalido() {
        assertTrue(libraryService.isCpfValido("123.456.789-09"));
        assertFalse(libraryService.isCpfValido("111.111.111-11"));
        assertFalse(libraryService.isCpfValido("123"));
        assertFalse(libraryService.isCpfValido(null));
    }

    @Test
    void deveCriarUsuarioComPerfilPadraoLeitor() {
        User u = new User("Maria", "maria@guiar.org", "12345678909", null);
        User criado = libraryService.criarUsuario(u);

        assertEquals("LEITOR", criado.role);
        verify(userRepository, times(1)).persist(u);
    }

    @Test
    void deveRejeitarUsuarioComCpfInvalido() {
        User u = new User("Maria", "maria@guiar.org", "00000000000", "LEITOR");
        assertThrows(WebApplicationException.class, () -> libraryService.criarUsuario(u));
    }

    @Test
    void deveCadastrarLivroQuandoAdminEBloquearQuandoLeitor() {
        Book book = new Book("A Cabana", "William P. Young", 3);
        Book salvo = libraryService.cadastrarLivro(book, "ADMIN");

        assertEquals(3, salvo.availableQuantity);
        verify(bookRepository, times(1)).persist(book);

        assertThrows(WebApplicationException.class,
                () -> libraryService.cadastrarLivro(book, "LEITOR"));
    }

    @Test
    void deveBloquearEmprestimoQuandoEstoqueZerado() {
        User leitor = new User("Joao", "joao@guiar.org", "12345678909", "LEITOR");
        Book livroSemEstoque = new Book("Dom Casmurro", "Machado de Assis", 2);
        livroSemEstoque.availableQuantity = 0;

        when(userRepository.findById(1L)).thenReturn(leitor);
        when(bookRepository.findById(10L)).thenReturn(livroSemEstoque);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> libraryService.solicitarEmprestimo(1L, 10L));
        assertEquals(400, ex.getResponse().getStatus());
    }

    @Test
    void deveDecrementarEstoqueAoAprovarEIncrementarAoDevolver() {
        User leitor = new User("Joao", "joao@guiar.org", "12345678909", "LEITOR");
        Book livro = new Book("O Peregrino", "John Bunyan", 2);

        when(userRepository.findById(1L)).thenReturn(leitor);
        when(bookRepository.findById(5L)).thenReturn(livro);

        Loan emprestimo = libraryService.solicitarEmprestimo(1L, 5L);
        assertEquals("PENDING", emprestimo.status);

        when(loanRepository.findById(100L)).thenReturn(emprestimo);

        Loan aprovado = libraryService.aprovarEmprestimo(100L, "ADMIN");
        assertEquals("APPROVED", aprovado.status);
        assertEquals(1, livro.availableQuantity);

        Loan devolvido = libraryService.devolverEmprestimo(100L, "ADMIN");
        assertEquals("RETURNED", devolvido.status);
        assertEquals(2, livro.availableQuantity);
    }

    @Test
    void devePermitirPromocaoApenasPorSuperAdmin() {
        User leitor = new User("Carlos", "carlos@guiar.org", "12345678909", "LEITOR");
        when(userRepository.findById(2L)).thenReturn(leitor);

        assertThrows(WebApplicationException.class,
                () -> libraryService.promoverParaAdmin(2L, "ADMIN"));

        User promovido = libraryService.promoverParaAdmin(2L, "SUPERADMIN");
        assertEquals("ADMIN", promovido.role);
    }

    @Test
    void deveSanitizarTagsHtmlAoEnviarMensagemNoChat() {
        User leitor = new User("Maria", "maria@guiar.org", "12345678909", "LEITOR");
        when(userRepository.findById(1L)).thenReturn(leitor);

        Message msg = libraryService.enviarMensagem(1L, "<script>alert(1)</script>Ola");
        assertFalse(msg.content.contains("<script>"));
        assertTrue(msg.content.contains("&lt;script&gt;"));
        verify(messageRepository, times(1)).persist(msg);
    }
}
