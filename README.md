# API Biblioteca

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
| POST | `/livros` | Cria livro |
| GET | `/livros`, `/livros/{id}` | Lista / busca livro |
| PUT | `/livros/{id}` | Atualiza livro |
| DELETE | `/livros/{id}` | Exclui livro (409 se tiver histórico) |
| POST | `/membros` | Cria membro (`tipo`: `ALUNO` ou `PROFESSOR`) |
| GET | `/membros`, `/membros/{id}` | Lista / busca membro |
| PUT | `/membros/{id}` | Atualiza nome e e-mail (tipo é imutável) |
| DELETE | `/membros/{id}` | Exclui membro (409 se tiver histórico) |
| POST | `/emprestimos` | Cria empréstimo (`livroId`, `membroId`) → 201 |
| POST | `/emprestimos/{id}/devolucao` | Devolve e calcula multa → 200 |
| GET | `/emprestimos?ativos=true` | Lista empréstimos |
| GET | `/relatorios/mais-emprestados?limite=5` | Livros mais emprestados |
| GET | `/relatorios/atrasados` | Empréstimos atrasados |
| GET | `/actuator/health` | Saúde da aplicação |

Erros: 400 (validação), 404 (não encontrado), 409 (indisponível, duplicidade, já devolvido, exclusão não permitida), 422 (limite de empréstimos).

Exemplo (criar livro e membro, depois o empréstimo):

```bash
curl -X POST localhost:8080/livros -H 'Content-Type: application/json' \
  -d '{"titulo":"Dom Casmurro","autor":"Machado de Assis","isbn":"9788535910663","categoria":"Romance","quantidadeExemplares":2}'

curl -X POST localhost:8080/membros -H 'Content-Type: application/json' \
  -d '{"nome":"Ana","email":"ana@exemplo.com","tipo":"ALUNO"}'

curl -i -X POST localhost:8080/emprestimos -H 'Content-Type: application/json' \
  -d '{"livroId":1,"membroId":1}'   # HTTP/1.1 201
```

## Fluxo de branches

Todo trabalho é feito na `dev`; a `main` só recebe código por pull request `dev` → `main` com merge commit, e o CI precisa estar verde para o merge.

## Onde cada critério das metas é atendido

| Critério | Onde fica evidente |
|---|---|
| POO | [`Membro`](src/main/java/br/com/biblioteca/membro/Membro.java) abstrata → [`Aluno`](src/main/java/br/com/biblioteca/membro/Aluno.java), [`Professor`](src/main/java/br/com/biblioteca/membro/Professor.java) (limite, prazo e multa polimórficos); regras encapsuladas em [`Emprestimo`](src/main/java/br/com/biblioteca/emprestimo/Emprestimo.java) |
| Coleções | `List`/`Map` em [`RelatorioService`](src/main/java/br/com/biblioteca/relatorio/RelatorioService.java) e [`EmprestimoService`](src/main/java/br/com/biblioteca/emprestimo/EmprestimoService.java) |
| Streams | [`RelatorioService`](src/main/java/br/com/biblioteca/relatorio/RelatorioService.java): mais emprestados (`groupingBy` + `counting` + `sorted` + `limit`) e atrasados (`filter`) |
| Exceções | Hierarquia em [`RegraNegocioException`](src/main/java/br/com/biblioteca/common/RegraNegocioException.java) e [`RecursoNaoEncontradoException`](src/main/java/br/com/biblioteca/common/RecursoNaoEncontradoException.java), mais as filhas em `livro`, `membro` e `emprestimo`, mapeadas para 404/409/422 |
| JUnit | Testes unitários do domínio, sem Spring: [`MembroTest`](src/test/java/br/com/biblioteca/membro/MembroTest.java), [`EmprestimoTest`](src/test/java/br/com/biblioteca/emprestimo/EmprestimoTest.java), [`LivroTest`](src/test/java/br/com/biblioteca/livro/LivroTest.java), [`RelatorioServiceTest`](src/test/java/br/com/biblioteca/relatorio/RelatorioServiceTest.java) |
| Projeto versionado | Branch `dev` → PR → `main` (ver "Fluxo de branches") |
| API REST funcional | Controllers: [`LivroController`](src/main/java/br/com/biblioteca/livro/LivroController.java), [`MembroController`](src/main/java/br/com/biblioteca/membro/MembroController.java), [`EmprestimoController`](src/main/java/br/com/biblioteca/emprestimo/EmprestimoController.java), [`RelatorioController`](src/main/java/br/com/biblioteca/relatorio/RelatorioController.java) |
| Validação | Bean Validation nos DTOs, ex.: [`LivroRequest`](src/main/java/br/com/biblioteca/livro/LivroRequest.java), [`MembroRequest`](src/main/java/br/com/biblioteca/membro/MembroRequest.java) → 400 |
| Testes nos endpoints principais | `@SpringBootTest` + MockMvc: [`LivroControllerTest`](src/test/java/br/com/biblioteca/livro/LivroControllerTest.java), [`MembroControllerTest`](src/test/java/br/com/biblioteca/membro/MembroControllerTest.java), [`EmprestimoControllerTest`](src/test/java/br/com/biblioteca/emprestimo/EmprestimoControllerTest.java), [`RelatorioControllerTest`](src/test/java/br/com/biblioteca/relatorio/RelatorioControllerTest.java) |
| Multi-stage build | [`Dockerfile`](Dockerfile): estágio de build (JDK + Maven) e de runtime (só JRE), usuário não-root |
| App roda via container | [`docker-compose.yml`](docker-compose.yml): API + PostgreSQL |
| CI: build + lint + testes a cada push/PR | [`.github/workflows/ci.yml`](.github/workflows/ci.yml): `./mvnw verify` (Checkstyle + testes) + build da imagem + smoke test; regras do lint em [`checkstyle-suppressions.xml`](checkstyle-suppressions.xml) e [`pom.xml`](pom.xml) |
