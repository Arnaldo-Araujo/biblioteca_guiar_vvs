# Biblioteca Guiar - Validacao e Verificacao de Sistemas (IFRS)

**Estudante:** Arnaldo Bezerra de Araujo Junior  
**Professor:** Rodrigo Prestes Machado  
**Disciplina:** Validacao e Verificacao de Sistemas - IFRS

## Sobre o Projeto

O sistema **Biblioteca Guiar** gerencia o acervo de livros, usuarios, emprestimos/devolucoes e mensagens de chat interno de uma biblioteca comunitaria, implementando controle de acesso em tres niveis (`LEITOR`, `ADMIN` e `SUPERADMIN`).

O projeto foi desenvolvido em **Java** com o framework **Quarkus**, persistencia em **SQLite** via Hibernate ORM com Panache e gerenciamento de build via **Apache Maven**.

## Estrutura do Repositorio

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

## Credenciais e Perfis Padrao para Testes

Nas requisicoes REST e testes do sistema, o cabecalho `X-User-Role` identifica o perfil do usuario (`LEITOR`, `ADMIN` ou `SUPERADMIN`):

| Perfil | E-mail | Senha de Referencia | CPF Valido |
| :--- | :--- | :--- | :--- |
| `SUPERADMIN` | `superadmin@guiar.org` | `Guiar@Super2026!` | `11144477735` |
| `ADMIN` | `admin@guiar.org` | `Guiar@Admin2026!` | `52998224725` |
| `LEITOR` | `leitor@guiar.org` | `Guiar@Leitor2026!` | `12345678909` |

## Como Executar os Testes e Relatorios

Para rodar toda a bateria de testes (Unitarios, Componente, Sistema e Seguranca), gerar o relatorio de cobertura do **JaCoCo** e executar a analise estatica com **PMD**:

```bash
mvn clean test pmd:pmd
```

- Relatorio de Cobertura (JaCoCo): `target/jacoco-report/index.html` (copia disponivel em `relatorios/jacoco-index.html`)
- Relatorio de Analise Estatica (PMD): `target/site/pmd.html` (copia disponivel em `relatorios/pmd.html`)

Para executar a aplicacao em modo de desenvolvimento (`http://localhost:8080`) e rodar o teste de carga com **K6**:

```bash
mvn quarkus:dev
k6 run k6/teste-carga.js
```
