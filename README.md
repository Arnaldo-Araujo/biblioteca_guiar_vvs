# 📚 Biblioteca Guiar — Validação e Verificação de Sistemas (VVS - IFRS)

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Quarkus](https://img.shields.io/badge/Quarkus-3.15-4695EB?style=for-the-badge&logo=quarkus&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9+-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![JUnit 5](https://img.shields.io/badge/JUnit_5-25A162?style=for-the-badge&logo=junit5&logoColor=white)

> **Estudante:** Arnaldo Bezerra de Araujo Junior  
> **Professor:** Rodrigo Prestes Machado  
> **Instituição:** Instituto Federal do Rio Grande do Sul (IFRS)  
> **Disciplina:** Validação e Verificação de Sistemas (VVS)  
> **Agentes Utilizados (`.agents`):** `devops` · `documentador` · `qa-tester` · `arquiteto`

---

## 📌 1. Sobre o Projeto

O **Biblioteca Guiar** é um sistema de gestão de biblioteca (originalmente idealizado para a Igreja Metodista de Palmas no projeto Extensionista da Unitins) desenvolvido em **Java 21 com Quarkus**.

O sistema permite o controle de acervo de livros, gestão de usuários com **Controle de Acesso Baseado em Papéis (RBAC)** em três níveis (`LEITOR`, `ADMIN` e `SUPER_ADMIN`), fluxo completo de empréstimos e devoluções com controle atômico de estoque, e um módulo de chat interno entre leitores e a administração.

---

## 🗂️ 2. Estrutura de Documentação e Configuração

| Arquivo | Descrição |
| :--- | :--- |
| [PLANEJAMENTO_PROJETO.md](PLANEJAMENTO_PROJETO.md) | Planejamento estratégico passo a passo para alcançar a nota máxima na disciplina. |
| [docs/ENUNCIADO.md](docs/ENUNCIADO.md) | Enunciado oficial do projeto de Validação e Verificação de Sistemas. |
| [docs/ETAPA_1_DEFINICAO_PROJETO.md](docs/ETAPA_1_DEFINICAO_PROJETO.md) | Documento da Etapa 1 (Definição do Sistema, Linguagem Java e Framework Quarkus). |
| [docs/DOCUMENTACAO_VVS_IFRS.md](docs/DOCUMENTACAO_VVS_IFRS.md) | Especificação completa: Requisitos Funcionais (RF), Não Funcionais (RNF), Casos de Uso e Arquitetura Quarkus. |
| [docs/plano-de-teste.md](docs/plano-de-teste.md) | **[Entregável 1]** Plano de Teste completo (Escopo, Estratégia, Critérios, Riscos, Cronograma e Ferramentas). |
| [docs/CONFIGURACOES_E_SENHAS.md](docs/CONFIGURACOES_E_SENHAS.md) | Credenciais padrão dos perfis de teste (`SUPER_ADMIN`, `ADMIN`, `LEITOR`), senhas do banco e configurações Quarkus. |
| [config/application.properties](config/application.properties) | Arquivo central de configuração do Quarkus (porta HTTP, banco H2/SQLite, credenciais e perfis `%dev`, `%test`, `%prod`). |
| [.env.example](.env.example) | Variáveis de ambiente e credenciais padrão da aplicação e suíte de testes. |
| [antigravity.config.json](antigravity.config.json) | Mapeamento dos 21 agentes especializados da pasta `.agents/`. |

---

## 🔐 3. Credenciais e Senhas Padrão do Sistema (Ambiente de Avaliação / Testes)

Para facilitar a execução dos testes manuais, automatizados (Unitários, Componente, Sistema E2E, Carga e Segurança) e a correção pelo professor, o sistema é inicializado com as seguintes credenciais padrão:

### 3.1. Usuários da Aplicação (RBAC)

| Perfil (`Role`) | Nome | E-mail / Login | Senha Padrão | CPF | Permissões Principais |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`SUPER_ADMIN`** | Arnaldo Super Admin | `superadmin@guiar.org` | `Guiar@Super2026!` | `111.444.777-35` | Acesso total + promoção de usuários para `ADMIN` e configurações globais. |
| **`ADMIN`** | Bibliotecário Admin | `admin@guiar.org` | `Guiar@Admin2026!` | `529.982.247-25` | Cadastrar/editar/excluir livros, aprovar/rejeitar empréstimos, registrar devoluções e responder chat. |
| **`LEITOR`** | Maria Leitora | `leitor@guiar.org` | `Guiar@Leitor2026!` | `123.456.789-09` | Consultar acervo, solicitar empréstimos, ver histórico próprio e enviar mensagens no chat. |
| **`LEITOR`** | João Membro | `joao@guiar.org` | `Guiar@Joao2026!` | `987.654.321-00` | Usuário secundário para testes de concorrência de estoque e isolamento de histórico. |

### 3.2. Banco de Dados e Serviços (Quarkus)

| Recurso | Chave / Propriedade | Valor Padrão |
| :--- | :--- | :--- |
| **Servidor HTTP Quarkus (Dev/Prod)** | `quarkus.http.port` | `8080` (`http://localhost:8080`) |
| **Servidor HTTP Quarkus (Testes)** | `quarkus.http.test-port` | `8081` (`http://localhost:8081`) |
| **Banco de Dados (JDBC URL)** | `quarkus.datasource.jdbc.url` | `jdbc:h2:mem:biblioteca_guiar;DB_CLOSE_DELAY=-1` |
| **Usuário do Banco de Dados** | `quarkus.datasource.username` | `guiar_admin` |
| **Senha do Banco de Dados** | `quarkus.datasource.password` | `Guiar@DbPass2026` |
| **Segredo Token / Auth Header** | `biblioteca.security.secret` | `VVS-IFRS-Quarkus-SecretKey-2026-BibliotecaGuiar` |

*(Consulte [docs/CONFIGURACOES_E_SENHAS.md](docs/CONFIGURACOES_E_SENHAS.md) para detalhes adicionais de headers REST e configuração).*

---

## 🧪 4. Ferramentas de Verificação e Validação (VVS)

- **Análise Estática:** Apache Maven **PMD Plugin** & **Checkstyle Plugin**
- **Testes Unitários & Cobertura:** **JUnit 5** + **Mockito** + **JaCoCo** (Meta $\ge 80\%$)
- **Testes de Componente:** **QuarkusTest** + **RestAssured** + **Hibernate ORM Panache (H2)**
- **Testes de Sistema (E2E):** **Playwright** / **Selenium WebDriver**
- **Testes Extras:** **K6** (Teste de Carga) + **Suíte OWASP SecurityTest** (RBAC, Injection/XSS e Proteção de Dados)
