# Biblioteca Guiar - Validacao e Verificacao de Sistemas (IFRS)

**Estudante:** Arnaldo Bezerra de Araujo Junior  
**Professor:** Rodrigo Prestes Machado  
**Disciplina:** Validacao e Verificacao de Sistemas - IFRS

## 1. Sobre o Projeto

O sistema **Biblioteca Guiar** gerencia o acervo de livros, usuarios, emprestimos/devolucoes e mensagens de chat interno de uma biblioteca comunitaria, implementando controle de acesso em tres niveis (`LEITOR`, `ADMIN` e `SUPERADMIN`).

O projeto foi desenvolvido em **Java** com o framework **Quarkus**, persistencia em **SQLite** via Hibernate ORM com Panache e gerenciamento de build via **Apache Maven**.

## 2. Estrutura do Repositorio

- `plano-de-teste.md`: Plano de teste contendo escopo, estrategia, criterios de entrada/saida, riscos, cronograma e ferramentas.
- `pom.xml`: Configuracao do Maven com Quarkus, JUnit 5, Mockito, RestAssured, Selenium HtmlUnitDriver, JaCoCo e PMD.
- `src/main/java/br/edu/ifrs/vvs/`:
  - `model/`: Entidades `Book`, `User`, `Loan` e `Message`.
  - `repository/`: Repositorios Panache de acesso ao banco SQLite.
  - `service/LibraryService.java`: Regras de negocio (validacao de CPF, controle de estoque no emprestimo/devolucao, validacao de permissoes RBAC e sanitizacao contra XSS no chat).
  - `resource/`: Endpoints REST (`/books`, `/users`, `/loans`, `/messages`).
- `src/main/resources/META-INF/resources/index.html`: Interface web do sistema para interacao do usuario e testes de sistema.
- `src/test/java/br/edu/ifrs/vvs/`:
  - `unit/LibraryServiceTest.java`: Testes unitarios isolados com **JUnit 5** e **Mockito**.
  - `component/BibliotecaComponentTest.java`: Testes de componente nos endpoints REST integrados ao banco com **RestAssured** e `@QuarkusTest`.
  - `system/BibliotecaSystemTest.java`: Teste de sistema ponta a ponta na interface web com **Selenium WebDriver (HtmlUnitDriver)**.
  - `security/BibliotecaSecurityTest.java`: Testes extras de seguranca (bloqueio de acesso indevido RBAC, neutralizacao de XSS no chat e tentativa de SQL Injection na busca).
- `k6/teste-carga.js`: Script extra de teste de carga com **K6**.
- `relatorios/`: Relatorios exportados da analise estatica (**PMD**), cobertura de codigo (**JaCoCo**) e resumo de execucao.

## 3. Credenciais e Perfis Padrao para Testes

Nas requisicoes REST e testes do sistema, o cabecalho `X-User-Role` identifica o perfil do usuario (`LEITOR`, `ADMIN` ou `SUPERADMIN`):

| Perfil | E-mail | Senha de Referencia | CPF Valido |
| :--- | :--- | :--- | :--- |
| `SUPERADMIN` | `superadmin@guiar.org` | `Guiar@Super2026!` | `11144477735` |
| `ADMIN` | `admin@guiar.org` | `Guiar@Admin2026!` | `52998224725` |
| `LEITOR` | `leitor@guiar.org` | `Guiar@Leitor2026!` | `12345678909` |

---

## 4. Manual de Execucao dos Testes

### 4.1. Pre-requisito: Configurar o JDK 21 no Terminal

O Quarkus 3.8 e o agente do JaCoCo requerem o **JDK 17 ou JDK 21**. Caso haja outra versao do Java no `PATH`, defina o `JAVA_HOME` antes de rodar o Maven:

**No Windows (PowerShell):**
```powershell
cd C:\Projetos\vvsfinal
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.11"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version
```

**No Linux (Manjaro / Lubuntu):**
```bash
cd ~/Projetos/vvsfinal
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
java -version
```

---

### 4.2. Rodar Todos os Testes + Cobertura JaCoCo + Analise Estatica PMD

Para validar todo o projeto com um unico comando:

```bash
mvn clean test pmd:pmd
```

Saida esperada ao final da execucao:
- `Tests run: 16, Failures: 0, Errors: 0, Skipped: 0`
- `BUILD SUCCESS`

---

### 4.3. Rodar Cada Nivel de Teste Separadamente

Utilize o parametro `-Dtest=NomeDaClasse` para executar cada etapa do trabalho individualmente:

#### A) Testes Unitarios (JUnit 5 + Mockito)
Valida isoladamente as regras de negocio da classe `LibraryService` (validacao de CPF, bloqueio de emprestimo sem estoque, baixa/devolucao de exemplar, permissoes RBAC e filtro anti-XSS):

```bash
mvn test -Dtest=LibraryServiceTest
```

#### B) Testes de Componente (QuarkusTest + RestAssured + SQLite)
Inicia a API REST com o banco SQLite e testa a integracao dos endpoints `/books`, `/users`, `/loans` e `/messages`, incluindo o ciclo completo `PENDING` -> `APPROVED` -> `RETURNED`:

```bash
mvn test -Dtest=BibliotecaComponentTest
```

#### C) Teste de Sistema / E2E (Selenium WebDriver na Interface Web)
Carrega a pagina `index.html` utilizando o **Selenium HtmlUnitDriver**, interage com os formularios e botoes como usuario final e valida as mensagens de retorno na interface:

```bash
mvn test -Dtest=BibliotecaSystemTest
```

#### D) Testes Extras de Seguranca (RBAC, XSS e SQL Injection)
Testa tentativas de acesso nao autorizado (`LEITOR` tentando cadastrar livro ou promover perfil para `ADMIN`, retornando `403 Forbidden`), sanitizacao de `<script>` no chat e tentativa de SQL Injection na busca de livros:

```bash
mvn test -Dtest=BibliotecaSecurityTest
```

---

### 4.4. Como Abrir os Relatorios Visuais no Navegador

#### Relatorio de Cobertura de Codigo (JaCoCo)
Gerado automaticamente apos `mvn test`:

```powershell
# Windows (PowerShell)
Start-Process "target\jacoco-report\index.html"
```
```bash
# Linux
xdg-open target/jacoco-report/index.html
```
*(Uma copia tambem esta salva em `relatorios/jacoco-index.html`).*

#### Relatorio de Analise Estatica (PMD)
```powershell
# Windows (PowerShell)
mvn pmd:pmd
Start-Process "target\site\pmd.html"
```
```bash
# Linux
mvn pmd:pmd && xdg-open target/site/pmd.html
```
*(Uma copia tambem esta salva em `relatorios/pmd.html`).*

---

### 4.5. Subir o Sistema ao Vivo e Executar o Teste de Carga (K6)

#### Passo 1: Iniciar o servidor Quarkus
```bash
mvn quarkus:dev
```
- **Interface Web:** http://localhost:8080/index.html
- **Swagger UI:** http://localhost:8080/q/swagger-ui

#### Passo 2: Testar requisicoes manualmente em outro terminal (Opcional)
```powershell
# 1. Cadastrar livro como ADMIN (Retorna 201 Created)
Invoke-RestMethod -Uri "http://localhost:8080/books" -Method Post `
  -Headers @{ "X-User-Role" = "ADMIN" } `
  -ContentType "application/json" `
  -Body '{"title":"O Peregrino","author":"John Bunyan","totalQuantity":5}'

# 2. Listar livros cadastrados
Invoke-RestMethod -Uri "http://localhost:8080/books" -Method Get

# 3. Tentar cadastrar livro como LEITOR (Bloqueado com 403 Forbidden)
Invoke-RestMethod -Uri "http://localhost:8080/books" -Method Post `
  -Headers @{ "X-User-Role" = "LEITOR" } `
  -ContentType "application/json" `
  -Body '{"title":"Livro Proibido","author":"Leitor","totalQuantity":1}'
```

#### Passo 3: Executar o Teste Extra de Carga com K6
Com o servidor Quarkus rodando na porta `8080`, abra outro terminal na pasta do projeto (`cd C:\Projetos\vvsfinal`) e execute:

```powershell
# Windows (PowerShell)
cd C:\Projetos\vvsfinal
$env:Path = "C:\Program Files\k6;$env:Path"
k6 run k6/teste-carga.js
```

```bash
# Linux
cd ~/Projetos/vvsfinal
k6 run k6/teste-carga.js
```

---

### 4.6. Tabela Resumo de Comandos

| Acao | Comando |
| :--- | :--- |
| **Ativar Java 21 (PowerShell)** | `$env:JAVA_HOME="C:\Program Files\Java\jdk-21.0.11"; $env:Path="$env:JAVA_HOME\bin;$env:Path"` |
| **Rodar todos os 16 testes + PMD** | `mvn clean test pmd:pmd` |
| **Rodar so Testes Unitarios** | `mvn test -Dtest=LibraryServiceTest` |
| **Rodar so Testes de Componente** | `mvn test -Dtest=BibliotecaComponentTest` |
| **Rodar so Teste de Sistema (Web)** | `mvn test -Dtest=BibliotecaSystemTest` |
| **Rodar so Testes de Seguranca** | `mvn test -Dtest=BibliotecaSecurityTest` |
| **Abrir Relatorio JaCoCo (HTML)** | `Start-Process "target\jacoco-report\index.html"` |
| **Abrir Relatorio PMD (HTML)** | `Start-Process "target\site\pmd.html"` |
| **Subir o sistema + Swagger UI** | `mvn quarkus:dev` |
| **Rodar Teste de Carga (K6)** | `k6 run k6/teste-carga.js` |
