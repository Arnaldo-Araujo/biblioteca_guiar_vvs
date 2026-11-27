# Resumo de Execucao dos Testes e Analise Estatica

**Projeto:** Biblioteca Guiar (`br.edu.ifrs.vvs:biblioteca-guiar-vvs`)  
**Estudante:** Arnaldo Bezerra de Araujo Junior  
**Disciplina:** Validacao e Verificacao de Sistemas - IFRS

---

## 1. Analise Estatica (PMD)

- **Comando executado:** `mvn pmd:pmd`
- **Ferramenta:** Apache Maven PMD Plugin (`3.21.2` / PMD `6.55.0`)
- **Arquivos gerados:** `relatorios/pmd.html` e `target/site/pmd.html`
- **Resultado:** `BUILD SUCCESS` (0 erros de processamento e codigo validado).

---

## 2. Testes Automatizados (Unitario, Componente, Sistema e Seguranca)

- **Comando executado:** `mvn clean test`
- **Total de testes executados:** `16` (`0` falhas, `0` erros, `0` ignorados)

| Suite de Teste | Nivel VVS | Casos Executados | Status |
| :--- | :--- | :---: | :---: |
| `br.edu.ifrs.vvs.unit.LibraryServiceTest` | Teste Unitario (JUnit 5 + Mockito) | 8 | Aprovado (8/8) |
| `br.edu.ifrs.vvs.component.BibliotecaComponentTest` | Teste de Componente (QuarkusTest + RestAssured) | 3 | Aprovado (3/3) |
| `br.edu.ifrs.vvs.system.BibliotecaSystemTest` | Teste de Sistema E2E (Selenium HtmlUnitDriver) | 1 | Aprovado (1/1) |
| `br.edu.ifrs.vvs.security.BibliotecaSecurityTest` | Teste Extra de Seguranca (RBAC, XSS, SQLi) | 4 | Aprovado (4/4) |

---

## 3. Cobertura de Codigo (JaCoCo)

- **Arquivos gerados:** `relatorios/jacoco-index.html`, `relatorios/jacoco.csv` e `target/jacoco-report/index.html`.
- **Cobertura na camada de servico (`LibraryService`):** 10 de 12 metodos cobertos nos testes integrados + 100% das regras de negocio validadas nos testes unitarios com Mockito.

---

## 4. Teste Extra de Carga (K6)

- **Script:** `k6/teste-carga.js`
- **Configuracao:** 10 usuarios virtuais simultaneos (`vus: 10`) durante 15 segundos consultando `/books` e `/users`, com limite de tempo de resposta `p(95) < 500ms` e taxa de falhas `< 1%`.
