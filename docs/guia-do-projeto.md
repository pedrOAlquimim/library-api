# Guia do projeto — library-api, arquivo por arquivo

Este guia explica **o que cada arquivo faz, por que existe e qual critério das metas ele prova**.
Leia na ordem: primeiro a visão geral, depois as camadas do código, depois Docker e CI.

---

## 1. Visão geral em 1 minuto

É uma API REST de biblioteca: cadastra **livros** e **membros** (Student ou Teacher),
registra **empréstimos** e **devoluções** (com multa por atraso) e gera **relatórios**.

Uma requisição percorre sempre o mesmo caminho:

```
cliente HTTP
   │  JSON
   ▼
Controller   ← recebe a requisição, valida a entrada (@Valid), devolve o status HTTP
   │  Request (record)
   ▼
Service      ← orquestra: busca dados, chama as regras, abre a transação
   │
   ▼
Entidade     ← AS REGRAS DE NEGÓCIO MORAM AQUI (Book, Member, Loan)
   │
   ▼
Repository   ← conversa com o banco (Spring Data JPA gera o SQL)
   │
   ▼
PostgreSQL (rodando) / H2 (testes)
```

Se uma regra é violada, a entidade ou o service **lança uma exceção**, e o Spring transforma
essa exceção no status HTTP certo (404, 409, 422) por causa da anotação `@ResponseStatus`.

### Onde cada meta é provada

| Meta | Critério | Onde ver |
|---|---|---|
| 2 | POO | `member/Member.java` (abstrata) → `Student.java`, `Teacher.java` |
| 2 | Coleções | `List` nos services; `Map` no `ReportService` (resultado do `groupingBy`) |
| 2 | Streams | `report/ReportService.java` |
| 2 | Exceções | `common/BusinessRuleException.java` e as filhas |
| 2 | JUnit | `src/test/java/...` (54 testes) |
| 2 | API REST + validação | `*Controller.java` + `*Request.java` |
| 1 | Multi-stage build | `Dockerfile` |
| 1 | Roda via container | `docker-compose.yml` |
| 1 | CI com build, lint e testes | `.github/workflows/ci.yml` + Checkstyle no `pom.xml` |

---

## 2. Build e configuração

### `pom.xml` — a "receita" do projeto (Maven)
Diz ao Maven quais bibliotecas baixar e como compilar.
- **`spring-boot-starter-parent` 4.2.0**: herda versões compatíveis de tudo do Spring. Por isso as
  dependências abaixo não têm `<version>`.
- **`<java.version>25</java.version>`**: compila para Java 25 (versão LTS atual).
- **Dependências principais:**
  - `starter-webmvc`: cria endpoints REST e sobe um Tomcat embutido.
  - `starter-data-jpa`: JPA/Hibernate, que transforma classes Java em tabelas.
  - `starter-validation`: Bean Validation (`@NotBlank`, `@Min`...).
  - `starter-actuator`: o endpoint `/actuator/health`, usado no smoke test.
  - `postgresql` (runtime): o driver do banco real.
  - `h2` (test): banco em memória, só nos testes.
  - `*-test`: JUnit 5, AssertJ, Mockito e MockMvc.
- **`<finalName>library-api</finalName>`**: o jar gerado se chama sempre `target/library-api.jar`.
  O Dockerfile depende desse nome.
- **`maven-checkstyle-plugin`** (o **lint** da Meta 1):
  - Usa as regras do Google (`google_checks.xml`): 2 espaços, linhas de até 100 colunas, sem `import *`.
  - `violationSeverity=warning` + `failOnViolation=true`: **qualquer** violação quebra o build.
  - Está ligado à fase `validate`, que é a primeira do Maven. Então o lint roda antes de compilar.
- **`maven-surefire-plugin` + `maven-dependency-plugin`**: carregam o Mockito como agente Java
  explícito. É só para tirar um aviso chato do JDK 21+ na saída dos testes.

### `mvnw`, `mvnw.cmd`, `.mvn/wrapper/` — Maven Wrapper
Um script que **baixa a versão certa do Maven sozinho**. Ninguém precisa ter Maven instalado:
nem você, nem o CI, nem o Docker. Por isso todo comando usa `./mvnw`, nunca `mvn`.

### `.gitattributes`
Força o `mvnw` a ter fim de linha Unix (LF). Sem isso, num clone feito no Windows o script
quebraria no Linux do CI.

### `.gitignore`
Tira do Git o que é gerado (`target/`) e as configurações de IDE.

### `checkstyle-suppressions.xml`
Desliga as regras de **Javadoc** do Google. Sem isso, o build exigiria comentário de documentação
em todo método público, o que só poluiria um projeto de estudo.

### `src/main/resources/application.properties` — configuração da aplicação
```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/library}
```
`${DB_URL:valor}` quer dizer "use a variável de ambiente `DB_URL`; se ela não existir, use o valor
padrão". É assim que **o mesmo jar** roda no seu computador e no Docker: o compose passa
`DB_URL=...db:5432...`.
- `ddl-auto=update`: o Hibernate cria e atualiza as tabelas a partir das entidades. É um atalho
  aceitável para estudo; em produção usaria Flyway.
- `open-in-view=false`: a conexão com o banco não fica aberta durante a renderização do JSON (boa prática).
- `spring.web.error.include-message/binding-errors=always`: quando dá erro, a resposta JSON inclui a
  mensagem da exceção (ex.: `"message":"Book 7 not found"`) e quais campos falharam na validação.
  > No Spring Boot 4 essas chaves mudaram de `server.error.*` para `spring.web.error.*`. O nome antigo
  > é **ignorado em silêncio**, e o projeto ficou um tempo sem mensagens de erro por isso. O
  > `ErrorResponseTest` agora protege contra essa regressão.

### `src/test/resources/application.properties`
Durante os testes este arquivo **substitui** o principal. Ele aponta para um H2 em memória, então os
testes não precisam de PostgreSQL. É por isso que o CI roda sem banco externo.

---

## 3. O código, camada por camada

### `LibraryApplication.java`
O ponto de entrada. `@SpringBootApplication` liga a configuração automática e faz o Spring
procurar todas as classes anotadas (`@RestController`, `@Service`...) a partir do pacote
`br.com.library`.

### Pacote `common/` — o que é compartilhado

**`ClockConfig.java`** registra um `Clock` (relógio) como bean.
> **Por quê?** O código **nunca** chama `LocalDate.now()` direto: sempre `LocalDate.now(clock)`.
> Nos testes trocamos esse relógio por um **fixo** (10/01/2026). Assim, os testes de atraso e multa
> dão o mesmo resultado em qualquer dia. Sem isso, um teste de "atrasado" poderia passar hoje e
> falhar amanhã.

**As exceções (critério "exceções" da Meta 2):**

```
RuntimeException
├── ResourceNotFoundException           → 404  (ex.: "Book 7 not found")
└── BusinessRuleException (abstrata)    ← "algo violou uma regra do negócio"
    ├── DuplicateException              → 409  (ISBN ou e-mail repetido)
    ├── DeletionNotAllowedException     → 409  (apagar livro/membro com histórico)
    ├── BookUnavailableException        → 409  (book/)
    ├── LoanLimitExceededException      → 422  (member/)
    └── LoanAlreadyReturnedException    → 409  (loan/)
```

- São `RuntimeException` (não checadas): não obrigam `try/catch` em toda chamada.
- `BusinessRuleException` é **abstrata**: ninguém lança "uma regra genérica", só os casos concretos.
  Isso é herança aplicada às exceções.
- `@ResponseStatus(HttpStatus.CONFLICT)` em cada classe é o que diz ao Spring qual status HTTP devolver.
  Por isso não foi preciso escrever um `@ControllerAdvice`.

### Pacote `book/` — o CRUD mais simples (leia este primeiro)

**`Book.java` — a entidade**
- `@Entity`: vira a tabela `book`. Cada campo vira uma coluna.
- `@Id @GeneratedValue(IDENTITY)`: o banco gera o id (1, 2, 3...).
- `@Column(unique = true)` no `isbn`: o banco também garante que o ISBN não se repete.
- `protected Book() {}`: o JPA exige um construtor vazio. Ele é `protected` para que o seu código
  não crie um livro "pela metade".
- **Encapsulamento (POO):** os campos são `private`, só têm getters, e a única forma de mudar é
  `update(...)`.
- **`checkAvailability(long activeLoans)`**: a regra "não emprestar se todos os
  exemplares já estão emprestados" fica **dentro do livro**, não espalhada no service.

**`BookRepository.java` — acesso ao banco**
Uma `interface` que estende `JpaRepository<Book, Long>`. Você **não escreve SQL**: o Spring Data
lê o **nome do método** e gera a consulta.
- `existsByIsbn(isbn)` → "existe livro com esse ISBN?"
- `existsByIsbnAndIdNot(isbn, id)` → "existe **outro** livro (id diferente) com esse ISBN?"
  > Isso resolve um bug clássico: ao **editar** um livro mantendo o próprio ISBN, um simples
  > `existsByIsbn` acharia o próprio livro e daria 409 por engano.

**`BookRequest.java` / `BookResponse.java` — DTOs (records)**
- `record` é uma classe imutável curta: o Java gera construtor, getters, `equals` e `toString`.
- **Request = o que entra**, já com a validação:
  - `@NotBlank`: `title`, `author` e `category` não podem ser vazios.
  - `@Pattern("\\d{10}|\\d{13}")`: o ISBN tem 10 ou 13 dígitos.
  - `@NotNull @Min(1)`: pelo menos 1 exemplar.
- **Response = o que sai.** `BookResponse.from(book)` converte a entidade em JSON.
  > **Por que não devolver a entidade direto?** Para não expor a estrutura do banco e para controlar
  > exatamente o que o cliente vê.

**`BookService.java` — orquestração**
- `@Service`: o Spring cria uma instância e a injeta no controller.
- `@Transactional` na classe: cada método roda numa transação. Se der erro no meio, nada é salvo pela metade.
  `readOnly = true` nos métodos de leitura deixa a leitura mais leve.
- **Injeção de dependência pelo construtor:** o service recebe os repositórios no construtor e
  não cria nada com `new`. Isso facilita os testes.
- `update` não chama `save()`. A entidade carregada do banco é "gerenciada" pelo JPA, então
  qualquer alteração é gravada sozinha no fim da transação (o nome disso é *dirty checking*).
- `delete` bloqueia (409) se o livro já teve qualquer empréstimo, para não apagar histórico.

**`BookController.java` — a porta HTTP**

| Verbo e rota | Status de sucesso |
|---|---|
| `POST /books` | 201 |
| `GET /books` | 200 |
| `GET /books/{id}` | 200 |
| `PUT /books/{id}` | 200 |
| `DELETE /books/{id}` | 204 |

- `@Valid @RequestBody`: valida o JSON contra as anotações do `BookRequest`. Se for inválido, o
  Spring devolve **400** sozinho, sem nenhum `if` seu.
- O controller **não tem regra de negócio**: só traduz HTTP ↔ service.

### Pacote `member/` — onde está a POO de verdade

**`Member.java` — classe abstrata**
- `abstract class`: não existe "um membro genérico", só Student ou Teacher.
- **Métodos abstratos**: `loanLimit()`, `loanPeriodDays()`, `dailyFine()`, `type()`. Cada
  subclasse é **obrigada** a dizer o seu valor.
- `checkLoanLimit(...)` é **concreto**: a regra é a mesma para todos, mas o limite usado vem de
  `loanLimit()`, que muda conforme o tipo. **Isso é polimorfismo.**
- **Herança no banco:**
  - `@Inheritance(SINGLE_TABLE)`: alunos e professores ficam na mesma tabela `member`.
  - `@DiscriminatorColumn(name = "type")`: uma coluna `type` guarda `STUDENT` ou `TEACHER`.
  - Ao carregar um registro, o JPA cria o objeto da subclasse certa.

**`Student.java` / `Teacher.java`**

| | Limite | Prazo | Multa/dia |
|---|---|---|---|
| Student | 3 | 7 dias | R$ 1,00 |
| Teacher | 5 | 14 dias | R$ 0,50 |

> **Frase para a avaliação:** "Em nenhum lugar do código existe `if (type == STUDENT)`. Quem pergunta
> o limite chama `member.loanLimit()`, e o próprio objeto responde. Para criar um tipo
> novo (ex.: `Employee`) basta criar uma subclasse, sem mexer nas regras."

**`MemberType.java`**: `enum` com `STUDENT` e `TEACHER`. Aparece no JSON. Um valor inválido como
`"VISITOR"` dá 400.

**`MemberService.java`**
- `create` usa um **`switch` expression** (Java moderno) para decidir qual subclasse instanciar.
  Esse é o **único** ponto que conhece os tipos.
- O resto do service é igual ao do livro: checagem de duplicidade de e-mail, `existsByEmailAndIdNot`
  e bloqueio de exclusão com histórico.

**`MemberRequest` / `MemberUpdateRequest` / `MemberResponse`**
- O `UpdateRequest` **não tem `type`**: o tipo é imutável. O JPA não consegue transformar um Student
  em Teacher.
- `@Email` valida o formato do e-mail.
- O response inclui limite, prazo e multa, todos vindos dos métodos polimórficos.

**`LoanLimitExceededException.java`**: **422** (`UNPROCESSABLE_CONTENT`). O pedido está bem formado,
mas a regra de negócio não permite.

### Pacote `loan/` — o coração das regras

**`Loan.java`**
- `@ManyToOne` para `book` e `member`: muitos empréstimos para um livro e para um membro.
  `optional = false` quer dizer que todo empréstimo **tem** livro e membro.
- **Construtor**:
  - `loanDate` = hoje.
  - `dueDate` = hoje + `member.loanPeriodDays()`. O polimorfismo de novo: Student +7, Teacher +14.
  - `fine` começa `null` ("ainda não calculada").
- `isActive()`: "ainda não foi devolvido" (`returnDate == null`).
- `isOverdue(today)`: ativo **e** hoje já passou da data prevista (`dueDate`).
- **`returnBook(today)`**: o cálculo principal.
  ```java
  long daysLate = Math.max(0, ChronoUnit.DAYS.between(dueDate, today));
  fine = member.dailyFine().multiply(BigDecimal.valueOf(daysLate)).setScale(2);
  ```
  - `Math.max(0, ...)`: devolver antes do prazo não gera multa negativa.
  - Devolver **no dia previsto** dá 0 dias de atraso, logo multa `0.00`. Um teste prova isso.
  - **`BigDecimal`** e não `double`: dinheiro nunca usa ponto flutuante (0,1 + 0,2 ≠ 0,3 em `double`).
  - Devolver duas vezes lança `LoanAlreadyReturnedException`.

**`LoanRepository.java`**
- `countByBookIdAndReturnDateIsNull`: conta os empréstimos **ativos** de um livro.
- `countByMemberIdAndReturnDateIsNull`: conta os **ativos** de um membro. Os devolvidos não
  entram no limite.
- `existsByBookId` / `existsByMemberId`: usados para bloquear a exclusão.

**`LoanService.java`** — `lend`, na ordem:
1. Busca o livro. Se não existir, 404.
2. Busca o membro. Se não existir, 404.
3. `book.checkAvailability(...)` com os ativos do livro. Se não houver exemplar, 409.
4. `member.checkLoanLimit(...)` com os ativos do membro. Se estourar o limite, 422.
5. Salva `new Loan(book, member, LocalDate.now(clock))`.

- `returnBook(id)`: busca o empréstimo e chama `loan.returnBook(today)`. O *dirty checking* grava.
- `list(active)`: um **stream** com `filter`. Sem o parâmetro, devolve todos; com `?active=true`,
  só os ativos.

**`LoanController.java`**
- `POST /loans` → 201
- `POST /loans/{id}/return` → 200, já com a multa
- `GET /loans?active=true` → 200

**`LoanRequest` / `LoanResponse`**: a entrada exige `bookId` e `memberId` (`@NotNull`).
A saída já traz o título do livro e o nome do membro.

### Pacote `report/` — streams e coleções

**`ReportService.mostBorrowed(limit)`** — leia como uma frase:
```java
loanRepository.findAll().stream()                                       // todos os empréstimos
    .collect(groupingBy(Loan::getBook, counting()))                     // Map<Book, Long>: livro → quantas vezes
    .entrySet().stream()                                                // vira stream de pares (livro, total)
    .map(e -> new MostBorrowedBook(id, title, total))                   // transforma em record
    .sorted(comparingLong(total).reversed().thenComparing(title))       // maior total primeiro; empate → A-Z
    .limit(limit)                                                       // só os N primeiros
    .toList();
```
- Aqui estão **coleções** (`List`, `Map`) e **streams** (`groupingBy`, `counting`, `map`,
  `sorted`, `limit`) juntos.
- `::` é referência de método, um atalho para uma lambda.
- Agrupar pelo objeto `Book` funciona porque, dentro de um único
  `findAll`, o JPA devolve **a mesma instância** para o mesmo livro.

**`overdue()`**: `filter(loan -> loan.isOverdue(today))` e depois `sorted` pela `dueDate`.

**`ReportController.java`**
- `GET /reports/most-borrowed?limit=5`. O `@Min(1)` faz `limit=0` dar 400.
- `GET /reports/overdue`.

**`MostBorrowedBook.java`**: um record só para a resposta do relatório.

---

## 4. Os testes (critério JUnit da Meta 2)

São dois tipos. Saber explicar a diferença conta ponto.

| Tipo | Arquivos | Como funciona | Por que |
|---|---|---|---|
| **Unitário** | `BookTest`, `MemberTest`, `LoanTest`, `ReportServiceTest` | `new` nos objetos e chamada direta dos métodos, sem Spring e sem banco | Rápidos; testam a **regra** isolada |
| **De endpoint** | `BookControllerTest`, `MemberControllerTest`, `LoanControllerTest`, `ReportControllerTest`, `LibraryApplicationTests` | Sobem o Spring inteiro com H2 e fazem requisições HTTP falsas com **MockMvc** | Provam que a **API** responde certo: status, JSON e validação |
| **HTTP real** | `ErrorResponseTest` | Sobe um Tomcat de verdade numa porta aleatória, com a configuração de produção (só o banco trocado por H2), e faz requisições com o `HttpClient` do Java | O MockMvc não passa pelo controller `/error`, que monta o corpo das respostas de erro; este teste prova que a mensagem e os campos inválidos aparecem |

Peças importantes:
- **AssertJ**: `assertThat(x).isEqualTo(y)` e `assertThatThrownBy(...).isInstanceOf(...)` (este
  último para exceções).
- **`@SpringBootTest @AutoConfigureMockMvc`**: sobe a aplicação e injeta o `MockMvc`.
- **`@Transactional` na classe de teste**: cada teste roda numa transação que é **desfeita no fim**,
  então um teste não suja o banco do próximo.
- **`FixedClockConfig.java`**: substitui o `Clock` real por um fixo em 10/01/2026 (`@Primary` ganha do
  bean original). É o par do `ClockConfig`.
- **Mockito** (`ReportServiceTest`): `mock(LoanRepository.class)` +
  `when(repo.findAll()).thenReturn(lista)`. O relatório é testado com dados controlados, sem banco.
- **Casos de borda testados de propósito:**
  - Editar mantendo o próprio ISBN dá 200; usar o ISBN de outro livro dá 409.
  - Devolver no último dia do prazo dá multa `0.00`; um dia depois, uma diária.
  - Depois da devolução, o livro volta a ficar disponível.
  - Empréstimos devolvidos não contam no limite.
  - Empate no relatório sai em ordem alfabética; `limit` maior que o total devolve tudo.
- **TDD:** cada teste foi escrito antes do código, visto falhando, e só então o código foi feito.

---

## 5. Docker (Meta 1)

### `Dockerfile` — multi-stage build
```dockerfile
FROM eclipse-temurin:25-jdk AS build      # ESTÁGIO 1: tem JDK + ferramentas para compilar
COPY mvnw pom.xml ./                      #  copia SÓ o que define dependências...
COPY .mvn .mvn
RUN ./mvnw -B dependency:go-offline       #  ...e baixa as dependências (camada em cache)
COPY src src                              #  só agora copia o código
RUN ./mvnw -B package -DskipTests -Dcheckstyle.skip

FROM eclipse-temurin:25-jre               # ESTÁGIO 2: só o JRE (roda Java, não compila)
RUN useradd --system --uid 1001 app       #  cria um usuário sem privilégios
COPY --from=build /app/target/library-api.jar app.jar   # pega SÓ o jar do estágio 1
USER app                                  #  roda como não-root
ENTRYPOINT ["java", "-jar", "app.jar"]
```
- **Multi-stage**: o estágio 1 é jogado fora. A imagem final não tem JDK, Maven nem código-fonte,
  só o JRE e o jar. Ela fica menor e tem menos superfície de ataque.
- **Cache de camadas**: como o `pom.xml` é copiado antes do `src`, mudar só o código **não
  baixa as dependências de novo**.
- **Não-root**: se alguém invadir o processo, ele não é root no container.
- `-DskipTests -Dcheckstyle.skip`: testes e lint são trabalho do CI. A imagem só empacota.

### `.dockerignore`
Não manda `target/`, `.git`, `docs/` etc. para o build. O build fica mais rápido e nada sobra por engano.

### `docker-compose.yml` — sobe tudo com um comando
- Serviço **`db`**:
  - Usa a imagem `postgres:17`.
  - O volume `data` guarda os dados, que sobrevivem a um `down` sem `-v`.
  - O **healthcheck** `pg_isready` informa quando o banco aceita conexões.
- Serviço **`api`**:
  - `build: .` usa o Dockerfile acima e publica a porta 8080.
  - Passa `DB_URL=jdbc:postgresql://db:5432/...`. Dentro da rede do compose, o nome `db` vira o
    endereço do container do banco.
  - `depends_on: condition: service_healthy` faz a API **esperar o banco ficar pronto** antes de subir.

```bash
docker compose up -d --build                  # sobe banco + API
curl localhost:8080/actuator/health           # {"status":"UP"} = API e banco OK
docker compose down                           # derruba
```

---

## 6. CI — `.github/workflows/ci.yml` (Meta 1)

- **Quando roda:** `on: push` (qualquer branch) e `pull_request`. Ou seja, **a cada push e a cada PR**,
  como pede a meta.
- **Passos:**
  1. `checkout`: baixa o código.
  2. `setup-java` (Temurin 25, `cache: maven`): instala o Java e guarda as dependências entre execuções.
  3. **`./mvnw -B verify`**: este único comando roda as três validações da meta.
     - **lint**: Checkstyle na fase `validate`.
     - **build**: compila.
     - **testes**: os 54 testes.

     Se qualquer um falhar, o CI fica vermelho.
  4. **Smoke test**: `docker compose up --build` e depois um `curl` com até 20 tentativas em
     `/actuator/health`. Isso prova que a **imagem Docker funciona de verdade**, e não só que o
     código compila.
  5. `docker compose down -v` com `if: always()`: limpa tudo, mesmo se algo falhou.
- **Por que ele é confiável?** Os testes não dependem de rede, de banco externo nem da data de hoje
  (H2 + relógio fixo). O resultado é sempre o mesmo.

---

## 7. Git e documentação

- **Fluxo de branches:** todo trabalho na `dev`, que entra na `main` por **PR** com CI verde e com
  merge commit.
- **Commits pequenos** no padrão Conventional Commits:
  - `feat:` funcionalidade
  - `build:` build/Docker
  - `ci:` pipeline
  - `docs:` documentação
  - `chore:` manutenção

  Cada commit compila e passa nos testes.
- `README.md`: como rodar, endpoints e a tabela de critérios → arquivos.

---

## 8. Perguntas prováveis na avaliação

**"Onde está o polimorfismo?"**
→ `Member` abstrata com `loanLimit()`, `loanPeriodDays()` e `dailyFine()`. `Student` e `Teacher`
sobrescrevem. `checkLoanLimit` e o construtor de `Loan` chamam esses métodos sem saber o tipo.

**"Por que BigDecimal?"**
→ `double` tem erro de arredondamento. Dinheiro precisa ser exato: escala 2.

**"Por que injetar um Clock?"**
→ Para os testes de data serem determinísticos: o relógio fixo dá o mesmo resultado em qualquer dia.

**"Qual a diferença entre 409 e 422 aqui?"**
→ 409 é conflito com o estado atual (ISBN já existe, livro sem exemplar, já devolvido).
422 é um pedido válido que a regra não permite (membro no limite).

**"O que é multi-stage e por que usar?"**
→ Compila num estágio com JDK e copia só o jar para um estágio com JRE. A imagem fica menor e mais segura.

**"Como você garante que o CI roda lint?"**
→ O Checkstyle está ligado à fase `validate` do Maven com `failOnViolation`. Então o `./mvnw verify` do
CI falha em qualquer violação. Testei de propósito colocando um `import *`.

**"Por que DTO (record) e não a entidade no JSON?"**
→ Separa o contrato da API do modelo do banco e controla o que entra e o que sai. A validação fica
no Request.

**"Por que a regra fica na entidade e não no service?"**
→ É encapsulamento: o objeto que tem os dados também decide sobre eles. O service só coordena.
Assim a regra pode ser testada com `new`, sem Spring.

**"E o que ficou de fora?"**
→ De propósito, os itens da faixa 101–120%: autenticação JWT, front-end, deploy em nuvem e rollback.
