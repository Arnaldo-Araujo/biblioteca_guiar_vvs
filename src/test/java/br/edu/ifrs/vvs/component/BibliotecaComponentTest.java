package br.edu.ifrs.vvs.component;

import br.edu.ifrs.vvs.repository.BookRepository;
import br.edu.ifrs.vvs.repository.LoanRepository;
import br.edu.ifrs.vvs.repository.MessageRepository;
import br.edu.ifrs.vvs.repository.UserRepository;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class BibliotecaComponentTest {

    @Inject
    LoanRepository loanRepository;

    @Inject
    MessageRepository messageRepository;

    @Inject
    BookRepository bookRepository;

    @Inject
    UserRepository userRepository;

    @BeforeEach
    @Transactional
    void limparBanco() {
        loanRepository.deleteAll();
        messageRepository.deleteAll();
        bookRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void deveCadastrarEConsultarLivroViaApiRest() {
        Integer bookId = given()
                .contentType(ContentType.JSON)
                .header("X-User-Role", "ADMIN")
                .body("{\"title\":\"A Cabana\",\"author\":\"William P. Young\",\"totalQuantity\":3}")
                .when()
                .post("/books")
                .then()
                .statusCode(201)
                .body("title", equalTo("A Cabana"))
                .body("availableQuantity", equalTo(3))
                .extract().path("id");

        given()
                .when()
                .get("/books/" + bookId)
                .then()
                .statusCode(200)
                .body("author", equalTo("William P. Young"));
    }

    @Test
    void deveExecutarCicloCompletoDeEmprestimoAprovacaoEDevolucao() {
        Integer userId = given()
                .contentType(ContentType.JSON)
                .body("{\"nome\":\"Maria Leitora\",\"email\":\"maria@guiar.org\",\"cpf\":\"12345678909\",\"role\":\"LEITOR\"}")
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .extract().path("id");

        Integer bookId = given()
                .contentType(ContentType.JSON)
                .header("X-User-Role", "ADMIN")
                .body("{\"title\":\"Cristianismo Puro e Simples\",\"author\":\"C. S. Lewis\",\"totalQuantity\":1}")
                .when()
                .post("/books")
                .then()
                .statusCode(201)
                .extract().path("id");

        // 1. Solicita emprestimo
        Integer loanId = given()
                .contentType(ContentType.JSON)
                .body("{\"userId\":" + userId + ",\"bookId\":" + bookId + "}")
                .when()
                .post("/loans")
                .then()
                .statusCode(201)
                .body("status", equalTo("PENDING"))
                .extract().path("id");

        // 2. Admin aprova emprestimo (estoque cai de 1 para 0)
        given()
                .header("X-User-Role", "ADMIN")
                .when()
                .put("/loans/" + loanId + "/approve")
                .then()
                .statusCode(200)
                .body("status", equalTo("APPROVED"));

        given()
                .when()
                .get("/books/" + bookId)
                .then()
                .statusCode(200)
                .body("availableQuantity", equalTo(0));

        // 3. Admin registra devolucao (estoque volta para 1)
        given()
                .header("X-User-Role", "ADMIN")
                .when()
                .put("/loans/" + loanId + "/return")
                .then()
                .statusCode(200)
                .body("status", equalTo("RETURNED"));

        given()
                .when()
                .get("/books/" + bookId)
                .then()
                .statusCode(200)
                .body("availableQuantity", equalTo(1));
    }

    @Test
    void deveEnviarEListarMensagensDoChat() {
        Integer userId = given()
                .contentType(ContentType.JSON)
                .body("{\"nome\":\"Joao\",\"email\":\"joao@guiar.org\",\"cpf\":\"98765432100\",\"role\":\"LEITOR\"}")
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .extract().path("id");

        given()
                .contentType(ContentType.JSON)
                .body("{\"senderId\":\"" + userId + "\",\"content\":\"Posso renovar o livro?\"}")
                .when()
                .post("/messages")
                .then()
                .statusCode(201)
                .body("content", equalTo("Posso renovar o livro?"));

        given()
                .when()
                .get("/messages")
                .then()
                .statusCode(200)
                .body("size()", equalTo(1));
    }
}
