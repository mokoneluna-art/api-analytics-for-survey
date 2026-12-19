# Ore's Baked Goods Survey & Analytics — Java Spring Boot + PostgreSQL

This folder is the **Java Spring Boot + PostgreSQL** implementation of Ore's Baked Goods Survey & Analytics app.

It serves the dietary-needs survey and analytics dashboard, stores submissions in PostgreSQL, and exposes the same survey/analytics API used by the dashboard.

The Node.js / Express + PostgreSQL counterpart is at [mokoneluna-art/new-survey-api-analytics-](https://github.com/mokoneluna-art/new-survey-api-analytics-).

## What this app does

- Serves the survey at `/` (`main/resources/static/index.html`) and the dashboard at `/analytics.html`
- Saves each submission with `POST /api/survey`
- Returns aggregated counts and free-text suggestions with `GET /api/analytics` (used by the dashboard pie charts)
- Returns raw rows with `GET /api/submissions` (used by the dashboard table)
- Exposes `GET /api/health` as a smoke test

Survey answers are stored as `step1`–`step6` plus optional `suggestions`. Hibernate creates/updates the `survey_response` table from the `SurveyResponse` entity on startup (`spring.jpa.hibernate.ddl-auto=update`).

## Stack

- Java (Maven `java.version` is `25` in `pom.xml`)
- Spring Boot 3.2.0 (`spring-boot-starter-web`, `spring-boot-starter-data-jpa`)
- PostgreSQL (`org.postgresql:postgresql`)
- Static HTML/CSS frontend served by Spring Boot (`index.html`, `analytics.html`, `suv.css`)
- Chart.js (loaded from CDN on the analytics page)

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
    index.html             (survey)
    analytics.html         (dashboard)
    suv.css
src/test/java/com/example/bakery/
  SurveyResponseTest.java
  SurveyControllerTest.java
```

Main code lives under `main/`, not Maven's default `src/main/`. `pom.xml` sets `sourceDirectory` to `main/java` and resources to `main/resources`. Tests use the standard `src/test/java` path.

Run Maven commands from this `bakery-survey-java/` directory.

## Running locally

Requires a JDK that can compile the `java.version` in `pom.xml` (currently `25`), Maven, and a local PostgreSQL database.

```bash
cd bakery-survey-java
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/bakery
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=yourpassword
mvn spring-boot:run
```

Then open http://localhost:8080 for the survey and http://localhost:8080/analytics.html for the dashboard.

The server port defaults to `8080` and can be overridden with the `PORT` environment variable.

Run the tests with:

```bash
mvn test
```

If the build fails because JDK 25 is not available, set `java.version` in `pom.xml` to a JDK you do have (for example `21`).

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

**New +** → **Web Service**, connect this repo, then:

- **Root Directory:** `bakery-survey-java` (this is where `pom.xml` lives)
- **Environment:** Docker, or "Java" native runtime if Render offers it for your account
- **Build Command:** `mvn clean package -DskipTests`
- **Start Command:** `java -jar target/bakery-survey-0.0.1-SNAPSHOT.jar`
- Add the three env vars from step 2. Render sets `PORT` automatically (already wired up in `application.properties`)

### 4. Verify

- `/` → the survey form
- Submit a response
- `/analytics.html` → total count, per-question pie charts, and the raw table should all populate
- `/api/health` → should return `"Bakery Survey Backend is working perfectly!"` as a quick smoke test

`spring.jpa.hibernate.ddl-auto=update` means the `survey_response` table is created automatically on first boot — no manual migration needed.
