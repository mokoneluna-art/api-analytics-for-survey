# Bakery Survey — Spring Boot Backend

## What changed from your uploaded files
- Added `SurveyResponse.java` (JPA entity) and `SurveyRepository.java` — these didn't exist before, only their tests did.
- `SurveyResponse` now matches your actual survey shape: `step1`–`step6` + `suggestions` (not the old `name`/`rating`/`feedback` placeholder).
- Added `SurveyController.java` with real endpoints: `POST /api/survey`, `GET /api/submissions`, `GET /api/analytics`, `GET /api/health`.
- Updated `SurveyResponseTest.java` and `SurveyControllerTest.java` to match the new model (the controller test now mocks `SurveyRepository` with Mockito, since the controller talks to a real database).
- Added `application.properties` for the Postgres connection.
- Copied your `suv.html` → `main/resources/static/index.html` (served automatically at `/`), `analytics.html`, and `suv.css` into `main/resources/static/`, so Spring Boot serves them directly — no separate frontend hosting needed.
- `pom.xml`: added `spring-boot-starter-data-jpa` and the `postgresql` driver. Left `java.version` at `25` as you had it — double check your build environment (and Render's) actually has a JDK 25 available, since that's a very recent release; drop it to `21` in `pom.xml` if you hit build errors.

## Project layout
```
pom.xml
main/java/com/example/bakery/
  BakerySurveyApplication.java
  SurveyResponse.java      (JPA entity)
  SurveyRepository.java    (Spring Data JPA)
  SurveyController.java    (REST endpoints)
main/resources/
  application.properties
  static/
    index.html   (your survey, was suv.html)
    analytics.html
    suv.css
src/test/java/com/example/bakery/
  SurveyResponseTest.java
  SurveyControllerTest.java
```
(This mirrors the non-standard `sourceDirectory`/`resources` paths already set in your `pom.xml` — main code lives under `main/`, not the Maven-default `src/main/`.)

## Running locally
```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/bakery
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=yourpassword
mvn spring-boot:run
```
Then open http://localhost:8080 for the survey, http://localhost:8080/analytics.html for the dashboard.

Run the tests with:
```bash
mvn test
```

## Deploying on Render

### 1. Create the Postgres database
**New +** → **PostgreSQL** in the Render dashboard, wait until it's "Available". Open it and copy the **Internal Database URL** — it looks like:
```
postgres://someuser:somepassword@dpg-xxxxx-a/somedbname
```

### 2. Convert that one URL into three Spring env vars
Spring's datasource properties want a JDBC URL, username, and password separately, not Render's combined URL. Splitting the example above:
- `SPRING_DATASOURCE_URL` = `jdbc:postgresql://dpg-xxxxx-a/somedbname` (same host/db, `jdbc:postgresql://` prefix, no credentials)
- `SPRING_DATASOURCE_USERNAME` = `someuser`
- `SPRING_DATASOURCE_PASSWORD` = `somepassword`

### 3. Create the Web Service
**New +** → **Web Service**, connect your repo, then:
- **Environment:** Docker, or "Java" native runtime if Render offers it for your account
- **Build Command:** `mvn clean package -DskipTests`
- **Start Command:** `java -jar target/bakery-survey-0.0.1-SNAPSHOT.jar`
- Add the three env vars from step 2, plus Render sets `PORT` automatically (already wired up in `application.properties`)

### 4. Verify
- `/` → the survey form
- Submit a response
- `/analytics.html` → total count, per-question pie charts, and the raw table should all populate
- `/api/health` → should return `"Bakery Survey Backend is working perfectly!"` as a quick smoke test

`spring.jpa.hibernate.ddl-auto=update` means the `survey_response` table is created automatically on first boot — no manual migration needed.
