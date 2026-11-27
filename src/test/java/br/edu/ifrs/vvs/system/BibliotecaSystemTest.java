package br.edu.ifrs.vvs.system;

import io.quarkus.test.common.http.TestHTTPResource;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;

import java.net.URL;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
class BibliotecaSystemTest {

    @TestHTTPResource("/index.html")
    URL indexUrl;

    @Test
    void deveInteragirComInterfaceWebPontaAPontaComoUsuarioFinal() {
        WebDriver driver = new HtmlUnitDriver(true);
        try {
            driver.get(indexUrl.toString());

            assertEquals("Biblioteca Guiar - VVS IFRS", driver.getTitle());
            WebElement heading = driver.findElement(By.id("app-title"));
            assertEquals("Biblioteca Guiar", heading.getText());

            // 1. Admin preenche e salva novo livro na interface
            WebElement btnSaveBook = driver.findElement(By.id("btn-save-book"));
            btnSaveBook.click();
            assertEquals("Livro cadastrado com sucesso", driver.findElement(By.id("status-msg")).getText());

            // 2. Leitor solicita emprestimo na interface
            WebElement btnRequestLoan = driver.findElement(By.id("btn-request-loan"));
            btnRequestLoan.click();
            assertTrue(driver.findElement(By.id("status-msg")).getText().contains("PENDING"));

            // 3. Admin aprova emprestimo na interface
            WebElement btnApproveLoan = driver.findElement(By.id("btn-approve-loan"));
            btnApproveLoan.click();
            assertTrue(driver.findElement(By.id("status-msg")).getText().contains("APPROVED"));

            // 4. Usuario envia mensagem no chat
            WebElement chatInput = driver.findElement(By.id("chat-input"));
            chatInput.sendKeys("Obrigado pela aprovacao!");
            driver.findElement(By.id("btn-send-chat")).click();
            assertEquals("Mensagem enviada ao chat", driver.findElement(By.id("status-msg")).getText());
        } finally {
            driver.quit();
        }
    }
}
