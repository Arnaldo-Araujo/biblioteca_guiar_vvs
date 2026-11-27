# Plano de Teste - Biblioteca Guiar

**Estudante:** Arnaldo Bezerra de Araujo Junior  
**Professor:** Rodrigo Prestes Machado  
**Disciplina:** Validação e Verificação de Sistemas (IFRS)  
**Sistema:** Biblioteca Guiar (Quarkus / Java)

---

## 1. Escopo do Teste

O sistema **Biblioteca Guiar** gerencia o acervo de livros, usuários, empréstimos e mensagens de chat interno de uma biblioteca comunitária, possuindo três níveis de acesso: `LEITOR`, `ADMIN` e `SUPERADMIN`.

### O que será testado
- **Regras de negócio de empréstimo e estoque:** bloqueio de solicitação quando não há exemplares disponíveis (`availableQuantity == 0`), baixa de 1 unidade no estoque ao aprovar o empréstimo e devolução de 1 unidade ao encerrar o empréstimo.
- **Controle de acesso por perfil (RBAC):** restrição de cadastro/exclusão de livros e aprovação de empréstimos apenas para `ADMIN` e `SUPERADMIN`, e promoção de usuários restrita ao `SUPERADMIN`.
- **Validações cadastrais:** validação de CPF, campos obrigatórios de usuários e livros, e sanitização básica de mensagens no chat.
- **Endpoints REST e Persistência:** operações de CRUD nas rotas `/books`, `/users`, `/loans` e `/messages` com banco de dados SQLite.
- **Interface Web (Sistema):** fluxo do usuário final consultando o acervo, cadastrando livros e solicitando empréstimos pela página web do sistema.
- **Testes extras (Carga e Segurança):** comportamento da API sob requisições concorrentes com K6 e validação contra falhas de autorização, XSS e injeção de parâmetros.

### O que não será testado
- Funcionamento interno do framework Quarkus, Hibernate Panache e driver JDBC do SQLite.
- Aspectos puramente visuais de layout (CSS) que não interferem na funcionalidade.

---

## 2. Estratégia de Teste

A verificação e validação do projeto foi dividida nos seguintes níveis:

1. **Análise Estática:** uso do plugin **PMD** integrado ao Maven (`mvn pmd:pmd`) para identificar más práticas, código morto ou problemas estruturais no código Java.
2. **Teste Unitário:** testes isolados da camada de regras de negócio (`LibraryService`) utilizando **JUnit 5** e **Mockito**, sem dependência de banco de dados ou servidor HTTP. A cobertura de código é aferida com o **JaCoCo**.
3. **Teste de Componente:** testes dos endpoints REST (`BookResource`, `LoanResource`, `UserResource`, `MessageResource`) integrados ao banco de dados utilizando **`@QuarkusTest`** e **RestAssured**.
4. **Teste de Sistema:** testes ponta a ponta da interface web (`index.html`) e do fluxo completo de usuário (Admin cadastra livro -> Leitor solicita empréstimo -> Admin aprova -> Leitor envia mensagem) utilizando **Selenium HtmlUnitDriver**.
5. **Testes Extras (Carga e Segurança):**
   - **Carga:** script em **K6** (`k6/teste-carga.js`) simulando múltiplos usuários simultâneos consultando livros e registrando empréstimos.
   - **Segurança:** bateria de testes automatizados (`BibliotecaSecurityTest`) verificando controle de acesso (HTTP 403 para leitores em rotas administrativas), sanitização de scripts HTML/XSS no chat e tentativa de SQL Injection na listagem/busca.

---

## 3. Critérios de Entrada e Saída

### Critérios de Entrada
- Código-fonte das entidades, serviços e endpoints compilando sem erros (`mvn test-compile`).
- Banco de dados local SQLite configurado no `application.properties`.

### Critérios de Saída
- 100% dos testes automatizados (unitários, componente, sistema e segurança) executando com sucesso (`0` falhas).
- Cobertura de código na camada de regras de negócio (`LibraryService`) igual ou superior a **80%** no relatório do JaCoCo.
- Execução da análise estática com PMD concluída sem erros críticos de compilação ou bloqueio.

---

## 4. Riscos e Mitigação

| Risco | Impacto | Mitigação |
| :--- | :--- | :--- |
| Estoque ficar negativo se dois empréstimos forem aprovados para o último livro | Alto | Validação de `availableQuantity <= 0` dentro de método transacional antes de aprovar o empréstimo. |
| Interferência de dados de um teste em outro no banco SQLite | Médio | Limpeza das tabelas (`Loan`, `Message`, `Book`, `User`) no `@BeforeEach` dos testes de componente e sistema. |
| Usuário com perfil `LEITOR` executar chamadas diretas na API de administrador | Alto | Verificação explícita do cabeçalho/perfil do usuário na camada de serviço e retorno de status `403 Forbidden`. |

---

## 5. Cronograma das Atividades

| Etapa | Atividade | Situação |
| :--- | :--- | :--- |
| **Etapa 1** | Definição do sistema, linguagem e framework (PDF / Proposta) | Concluído |
| **Etapa 2.1** | Elaboração do Plano de Teste (`plano-de-teste.md`) | Concluído |
| **Etapa 2.2** | Implementação das regras de negócio e configuração do PMD e JaCoCo no `pom.xml` | Concluído |
| **Etapa 2.3** | Implementação dos Testes Unitários (JUnit 5 + Mockito) | Concluído |
| **Etapa 2.4** | Implementação dos Testes de Componente (RestAssured) e de Sistema (Selenium/Web) | Concluído |
| **Etapa 2.5** | Implementação dos Testes Extras (Segurança e Carga com K6) e geração dos relatórios | Concluído |

---

## 6. Ambiente e Ferramentas Utilizadas

- **Linguagem:** Java 21
- **Framework Backend e Web:** Quarkus 3.8.3 (RESTEasy Reactive Jackson, Hibernate ORM Panache, Bean Validation)
- **Banco de Dados:** SQLite (`quarkus-jdbc-sqlite`)
- **Gerenciador de Build:** Apache Maven 3.9
- **Análise Estática:** Maven PMD Plugin (`maven-pmd-plugin`)
- **Testes Unitários e Mocks:** JUnit 5 + Mockito (`quarkus-junit5-mockito`)
- **Cobertura de Código:** JaCoCo (`jacoco-maven-plugin`)
- **Testes de Componente:** RestAssured (`rest-assured`)
- **Testes de Sistema (E2E Web):** Selenium WebDriver (`htmlunit3-driver`)
- **Testes de Carga e Segurança:** Grafana K6 e suíte de segurança RestAssured/JUnit 5
