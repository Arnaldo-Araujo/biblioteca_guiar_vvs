package br.edu.ifrs.vvs.security;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class BibliotecaSecurityTest {

    @Test
    void deveBloquearCadastroDeLivroPorPerfilLeitor() {
        given()
                .contentType(ContentType.JSON)
                .header("X-User-Role", "LEITOR")
                .body("{\"title\":\"Livro Invasor\",\"author\":\"Hacker\",\"totalQuantity\":1}")
                .when()
                .post("/books")
                .then()
                .statusCode(403);
    }

    @Test
    void deveBloquearPromocaoDePrivilegioPorUsuarioNaoSuperAdmin() {
        Integer userId = given()
                .contentType(ContentType.JSON)
                .body("{\"nome\":\"Teste\",\"email\":\"teste@guiar.org\",\"cpf\":\"12345678909\",\"role\":\"LEITOR\"}")
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .extract().path("id");

        given()
                .header("X-User-Role", "LEITOR")
                .when()
                .put("/users/" + userId + "/promote")
                .then()
                .statusCode(403);
    }

    @Test
    void deveNeutralizarXssNoEnvioDeMensagemDoChat() {
        Integer userId = given()
                .contentType(ContentType.JSON)
                .body("{\"nome\":\"Leitor XSS\",\"email\":\"xss@guiar.org\",\"cpf\":\"52998224725\",\"role\":\"LEITOR\"}")
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .extract().path("id");

        given()
                .contentType(ContentType.JSON)
                .body("{\"senderId\":\"" + userId + "\",\"content\":\"<script>alert('xss')</script>\"}")
                .when()
                .post("/messages")
                .then()
                .statusCode(201)
                .body("content", not(containsString("<script>")))
                .body("content", containsString("&lt;script&gt;"));
    }

    @Test
    void deveTratarTentativaDeSqlInjectionNaBuscaDeLivros() {
        given()
                .queryParam("q", "' OR '1'='1")
                .when()
                .get("/books")
                .then()
                .statusCode(200);
    }
}
