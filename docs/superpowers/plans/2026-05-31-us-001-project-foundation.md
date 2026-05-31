# US-001 Project Foundation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the initial local-first VeZone backend, frontend workspace, infrastructure, environment templates, and validation scripts.

**Architecture:** The backend is a single Spring Boot modular monolith under `src/backend` with context packages rooted at `com.vezone`. The frontend is an npm workspace under `src/frontend` with Vite React apps and feature/shared packages. Local infrastructure lives under `infra` and starts PostgreSQL plus MinIO.

**Tech Stack:** Java 21 target, Spring Boot 3.5.x, Maven, PostgreSQL, MinIO, React 19, TypeScript, Vite, Tailwind CSS 4, npm workspaces.

---

### Task 1: Backend Foundation

**Files:**
- Create: `src/backend/pom.xml`
- Create: `src/backend/src/main/java/com/vezone/VeZoneApplication.java`
- Create: `src/backend/src/main/java/com/vezone/shared/api/controller/HealthController.java`
- Create: `src/backend/src/main/resources/application.yml`
- Create: `src/backend/src/test/java/com/vezone/VeZoneApplicationTests.java`

- [ ] **Step 1: Add Spring Boot Maven project**

Use Spring Boot 3.x, Java 21 target, web, validation, security, data JPA,
PostgreSQL runtime, actuator, springdoc OpenAPI, and test dependencies.

- [ ] **Step 2: Add application and health endpoint**

Create `VeZoneApplication` and `/api/health` returning service metadata.

- [ ] **Step 3: Add backend configuration**

Use environment variables for datasource, JPA ddl-auto, timezone, and MinIO
placeholders.

- [ ] **Step 4: Add context smoke test**

Use `@SpringBootTest(properties = "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration")`
so the initial test proves the application context without requiring Docker.

- [ ] **Step 5: Run backend test**

Run: `mvn -f src/backend/pom.xml test`
Expected: `BUILD SUCCESS`.

### Task 2: Frontend Workspace Foundation

**Files:**
- Create: `src/frontend/package.json`
- Create: `src/frontend/tsconfig.base.json`
- Create: `src/frontend/apps/customer-web/*`
- Create: `src/frontend/apps/admin-web/*`
- Create: `src/frontend/packages/*/package.json`
- Create: `src/frontend/packages/*/src/index.ts`

- [ ] **Step 1: Add npm workspace scripts**

Root scripts should include `build`, `typecheck`, `dev:customer`, and
`dev:admin`.

- [ ] **Step 2: Add Vite React customer and admin shells**

Each app should render a simple first screen and import from shared workspace
packages.

- [ ] **Step 3: Add package placeholders**

Create package entrypoints for `ui`, `api-client`, `shared`, and feature
packages. These expose minimal typed constants/utilities only.

- [ ] **Step 4: Install dependencies**

Run: `npm install --prefix src/frontend`
Expected: lockfile is created.

- [ ] **Step 5: Run frontend checks**

Run: `npm run typecheck --prefix src/frontend` and
`npm run build --prefix src/frontend`
Expected: both pass.

### Task 3: Local Infrastructure And Env

**Files:**
- Create: `infra/docker-compose.yml`
- Create: `infra/postgres/README.md`
- Create: `infra/minio/README.md`
- Create: `.env.example`
- Create: `src/backend/.env.example`
- Create: `src/frontend/.env.example`

- [ ] **Step 1: Add Docker Compose**

Define PostgreSQL and MinIO services with health checks and named volumes.

- [ ] **Step 2: Add env examples**

Document backend, frontend, PostgreSQL, MinIO, and VNPay placeholder keys
without secrets.

- [ ] **Step 3: Validate compose syntax**

Run: `docker compose -f infra/docker-compose.yml config`
Expected: config renders successfully.

### Task 4: Harness Docs And Matrix

**Files:**
- Modify: `docs/product/validation.md`
- Modify: `docs/stories/epics/E01-foundation/US-001-project-foundation.md`
- Modify: `docs/TEST_MATRIX.md`

- [ ] **Step 1: Add concrete commands**

Update validation docs with the commands created by the scaffold.

- [ ] **Step 2: Mark US-001 evidence**

Record command results in the story packet and matrix. Mark proof yes only for
commands that actually passed.

- [ ] **Step 3: Run markdown sanity checks**

Run: `rg -n "TBD|TODO" docs/product docs/stories docs/TEST_MATRIX.md`
Expected: no relevant placeholders introduced by US-001.
