# Library API

API REST de uma biblioteca com empréstimos de livros, feita em Java 25 e Spring Boot. Cadastra livros e membros (aluno ou professor, com limite, prazo e multa diferentes), registra empréstimos e devoluções com cálculo de multa por atraso e gera relatórios. Roda em container Docker (multi-stage) com PostgreSQL, e o CI no GitHub Actions executa lint, testes e smoke test a cada push e PR.

## Como rodar

```bash
docker compose up -d --build
curl localhost:8080/actuator/health   # "status":"UP"
docker compose down                   # para tudo
```

## Como testar

```bash
./mvnw verify   # Checkstyle + testes unitários e de endpoint (H2 em memória)
```

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| POST | `/books` | Cria livro |
| GET | `/books`, `/books/{id}` | Lista / busca livro |
| PUT | `/books/{id}` | Atualiza livro |
| DELETE | `/books/{id}` | Exclui livro (409 se tiver histórico) |
| POST | `/members` | Cria membro (`type`: `STUDENT` ou `TEACHER`) |
| GET | `/members`, `/members/{id}` | Lista / busca membro |
| PUT | `/members/{id}` | Atualiza nome e e-mail (tipo é imutável) |
| DELETE | `/members/{id}` | Exclui membro (409 se tiver histórico) |
| POST | `/loans` | Cria empréstimo (`bookId`, `memberId`) → 201 |
| POST | `/loans/{id}/return` | Devolve e calcula multa → 200 |
| GET | `/loans?active=true` | Lista empréstimos |
| GET | `/reports/most-borrowed?limit=5` | Livros mais emprestados |
| GET | `/reports/overdue` | Empréstimos atrasados |
| GET | `/actuator/health` | Saúde da aplicação |

Erros: 400 (validação), 404 (não encontrado), 409 (indisponível, duplicidade, já devolvido, exclusão não permitida), 422 (limite de empréstimos).

Exemplo (criar livro e membro, depois o empréstimo):

```bash
curl -X POST localhost:8080/books -H 'Content-Type: application/json' \
  -d '{"title":"Dom Casmurro","author":"Machado de Assis","isbn":"9788535910663","category":"Romance","totalCopies":2}'

curl -X POST localhost:8080/members -H 'Content-Type: application/json' \
  -d '{"name":"Ana","email":"ana@example.com","type":"STUDENT"}'

curl -i -X POST localhost:8080/loans -H 'Content-Type: application/json' \
  -d '{"bookId":1,"memberId":1}'   # HTTP/1.1 201
```

## Fluxo de branches

Todo trabalho é feito na `dev`; a `main` só recebe código por pull request `dev` → `main` com merge commit, e o CI precisa estar verde para o merge.

## Onde cada critério das metas é atendido

| Critério | Onde fica evidente |
|---|---|
| POO | [`Member`](src/main/java/br/com/library/member/Member.java) abstrata → [`Student`](src/main/java/br/com/library/member/Student.java), [`Teacher`](src/main/java/br/com/library/member/Teacher.java) (limite, prazo e multa polimórficos); regras encapsuladas em [`Loan`](src/main/java/br/com/library/loan/Loan.java) |
| Coleções | `List`/`Map` em [`ReportService`](src/main/java/br/com/library/report/ReportService.java) e [`LoanService`](src/main/java/br/com/library/loan/LoanService.java) |
| Streams | [`ReportService`](src/main/java/br/com/library/report/ReportService.java): mais emprestados (`groupingBy` + `counting` + `sorted` + `limit`) e atrasados (`filter`) |
| Exceções | Hierarquia em [`BusinessRuleException`](src/main/java/br/com/library/common/BusinessRuleException.java) e [`ResourceNotFoundException`](src/main/java/br/com/library/common/ResourceNotFoundException.java), mais as filhas em `book`, `member` e `loan`, mapeadas para 404/409/422 |
| JUnit | Testes unitários do domínio, sem Spring: [`MemberTest`](src/test/java/br/com/library/member/MemberTest.java), [`LoanTest`](src/test/java/br/com/library/loan/LoanTest.java), [`BookTest`](src/test/java/br/com/library/book/BookTest.java), [`ReportServiceTest`](src/test/java/br/com/library/report/ReportServiceTest.java) |
| Projeto versionado | Branch `dev` → PR → `main` (ver "Fluxo de branches") |
| API REST funcional | Controllers: [`BookController`](src/main/java/br/com/library/book/BookController.java), [`MemberController`](src/main/java/br/com/library/member/MemberController.java), [`LoanController`](src/main/java/br/com/library/loan/LoanController.java), [`ReportController`](src/main/java/br/com/library/report/ReportController.java) |
| Validação | Bean Validation nos DTOs, ex.: [`BookRequest`](src/main/java/br/com/library/book/BookRequest.java), [`MemberRequest`](src/main/java/br/com/library/member/MemberRequest.java) → 400 |
| Testes nos endpoints principais | `@SpringBootTest` + MockMvc: [`BookControllerTest`](src/test/java/br/com/library/book/BookControllerTest.java), [`MemberControllerTest`](src/test/java/br/com/library/member/MemberControllerTest.java), [`LoanControllerTest`](src/test/java/br/com/library/loan/LoanControllerTest.java), [`ReportControllerTest`](src/test/java/br/com/library/report/ReportControllerTest.java) |
| Multi-stage build | [`Dockerfile`](Dockerfile): estágio de build (JDK + Maven) e de runtime (só JRE), usuário não-root |
| App roda via container | [`docker-compose.yml`](docker-compose.yml): API + PostgreSQL |
| CI: build + lint + testes a cada push/PR | [`.github/workflows/ci.yml`](.github/workflows/ci.yml): `./mvnw verify` (Checkstyle + testes) + build da imagem + smoke test; regras do lint em [`checkstyle-suppressions.xml`](checkstyle-suppressions.xml) e [`pom.xml`](pom.xml) |
