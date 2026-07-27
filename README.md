# AI-Based Interview Preparation Platform.
An AI-powered Interview Preparation Platform developed using Java, Spring Boot, and MySQL. The application helps users prepare for technical interviews through interactive mock interviews, coding practice, and performance tracking. It features secure user authentication, efficient backend APIs, and a scalable architecture, providing a realistic interview experience while helping users identify strengths and areas for improvement.

## Tech Stack

- Java 17, Spring Boot 3.3
- Spring Web, Spring Data JPA, Spring Security (JWT)
- H2 in-memory DB by default (zero setup) — MySQL profile included for production
- springdoc-openapi (Swagger UI)
- Pluggable AI evaluation: local heuristic scorer (default, no API key) or
  real LLM-based scoring via the Anthropic Claude API (optional)

## Project Structure

```
src/main/java/com/interviewprep/platform/
├── config/          SecurityConfig, DataSeeder (demo data)
├── controller/       REST endpoints (Auth, Questions, Sessions)
├── dto/              Request/response records
├── entity/           JPA entities (User, Question, InterviewSession, InterviewAnswer)
├── exception/        Custom exceptions + global handler
├── repository/       Spring Data JPA repositories
├── security/         JWT filter, JwtService, UserPrincipal
└── service/          Business logic + AnswerEvaluator (AI scoring interface)
    └── impl/         HeuristicAnswerEvaluator (default), LlmAnswerEvaluator (optional)
```

## Getting Started

### Prerequisites
- JDK 17+
- Maven 3.8+ (or use an IDE like IntelliJ that bundles Maven)

### Run it

```bash
mvn spring-boot:run
```

The app starts on `http://localhost:8080`. On startup, `DataSeeder` populates:
- An admin account: `admin@interviewprep.com` / `Admin@123`
- 10 sample questions across Java Core, Spring Boot, System Design, DSA, Behavioral

Swagger UI: `http://localhost:8080/swagger-ui.html`
H2 console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:interviewdb`, user `sa`, blank password)

### Build a runnable jar

```bash
mvn clean package
java -jar target/ai-interview-prep-platform.jar
```

## API Walkthrough (curl)

**1. Register a candidate**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Jane Doe","email":"jane@example.com","password":"secret123"}'
```
Response includes a JWT `token` — use it as `Authorization: Bearer <token>` below.

**2. Browse questions**
```bash
curl http://localhost:8080/api/questions?topic=Java%20Core&difficulty=MEDIUM \
  -H "Authorization: Bearer <token>"
```

**3. Start a mock interview session**
```bash
curl -X POST http://localhost:8080/api/sessions \
  -H "Authorization: Bearer <token>" -H "Content-Type: application/json" \
  -d '{"topic":"Java Core","difficulty":"MEDIUM","questionCount":3}'
```
Returns `sessionId` and the selected questions.

**4. Submit an answer (AI evaluates it instantly)**
```bash
curl -X POST http://localhost:8080/api/sessions/1/answers \
  -H "Authorization: Bearer <token>" -H "Content-Type: application/json" \
  -d '{"questionId":2,"answerText":"HashMap uses an array of buckets. Keys are hashed via hashCode() to find a bucket, and equals() resolves collisions within a bucket using a linked list, which treeifies into a red-black tree after 8 entries for O(log n) worst case."}'
```
Returns `{"score": 8.5, "feedback": "..."}`.

**5. Complete the session**
```bash
curl -X POST http://localhost:8080/api/sessions/1/complete \
  -H "Authorization: Bearer <token>"
```
Returns the final average score.

**6. View history**
```bash
curl http://localhost:8080/api/sessions -H "Authorization: Bearer <token>"
```

**Admin: add a question** (use the admin login above)
```bash
curl -X POST http://localhost:8080/api/questions \
  -H "Authorization: Bearer <admin_token>" -H "Content-Type: application/json" \
  -d '{"text":"What is a deadlock?","topic":"Java Core","difficulty":"MEDIUM","idealAnswerNotes":"mutual exclusion, hold and wait, circular wait, no preemption"}'
```

## AI Evaluation

Two interchangeable implementations of `AnswerEvaluator`:

1. **HeuristicAnswerEvaluator** (default, `app.ai.evaluator=heuristic`) — scores
   answers locally using completeness, rubric keyword overlap (against each
   question's `idealAnswerNotes`), and structured-reasoning signals. Fully
   offline, no API key, deterministic and explainable.

2. **LlmAnswerEvaluator** (`app.ai.evaluator=llm`) — calls the Anthropic
   Claude API for genuine semantic grading. Enable via:
   ```bash
   export ANTHROPIC_API_KEY=sk-ant-...
   mvn spring-boot:run -Dspring-boot.run.arguments=--app.ai.evaluator=llm
   ```
   or set `app.ai.evaluator: llm` in `application.yml`.

## Switching to MySQL

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```
Configure `DB_HOST`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` env vars as needed
(see `application-mysql.yml`).

## Notes on Extending

- **Password reset / email verification**: add fields to `User` + a mail service.
- **Frontend**: this is a pure REST API — pair it with React/Angular or Postman.
- **Rate limiting / refresh tokens**: extend `JwtService` and add a token blacklist/refresh table.
- **Analytics dashboard**: aggregate `InterviewAnswer.score` over time per user/topic.
