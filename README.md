# Finova

Multi-tenant cloud SaaS double-entry accounting platform built for **Sri Lankan SMEs** (VAT, SSCL, WHT, SVAT, RAMIS exports, multi-currency, accrual & cash basis reporting).

## Technology Stack

| Layer | Technology |
|---|---|
| **Frontend** | Next.js (App Router, RSC + Client Components), TypeScript, Tailwind CSS, Material UI, Axios, TanStack Query, Redux Toolkit, React Hook Form, Zod |
| **Backend** | Java 21, Spring Boot 3 (REST APIs), Apache Maven, Spring Data JPA / Hibernate, Flyway |
| **Auth & Security** | Keycloak (OIDC / OAuth2) + Spring Security (JWT Resource Server & per-tenant RBAC) |
| **Database & Cache** | MySQL 8.4 LTS (InnoDB) + Redis |
| **Object Storage** | AWS S3 / compatible (SaaS) & MinIO (local / on-prem) via unified S3 adapter |
| **Deployment & CI/CD** | Docker + Docker Compose, GitHub Actions |
| **Observability** | Prometheus + Grafana + Loki (structured JSON logs) |

## Repository Structure

```text
Finova/
├── backend/              # Spring Boot 3 (Java 21, Apache Maven)
├── frontend/             # Next.js (App Router, TypeScript, Tailwind, MUI)
├── infra/                # Docker Compose, MySQL init, Keycloak realm, Prometheus/Grafana/Loki
├── docs/                 # PRD & architecture docs
└── .github/workflows/    # GitHub Actions CI pipelines
```

## Local Quick Start

1. Copy environment variables:
   ```powershell
   Copy-Item .env.example .env
   ```
2. Start local infrastructure (MySQL 8.4, Redis, Keycloak, MinIO, Prometheus, Grafana, Loki):
   ```powershell
   docker compose --env-file .env -f infra/docker-compose.yml up -d
   ```
3. Run the backend (Spring Boot 3 + Flyway migrations):
   ```powershell
   cd backend
   mvn spring-boot:run
   ```
   - API: `http://localhost:8080/api/v1/system/info`
   - Swagger UI: `http://localhost:8080/swagger-ui.html`
   - Actuator Health: `http://localhost:8080/actuator/health`
   - Prometheus Metrics: `http://localhost:8080/actuator/prometheus`
4. Run the frontend (Next.js):
   ```powershell
   cd frontend
   npm install
   npm run dev
   ```
   - Web App: `http://localhost:3000`

### Local Service Consoles
- **Keycloak Admin:** `http://localhost:8081` (realm: `finova`)
- **MinIO Console:** `http://localhost:9001` (bucket: `finova-documents`)
- **Prometheus:** `http://localhost:9090`
- **Grafana:** `http://localhost:3001` (pre-configured Prometheus & Loki datasources)
- **Loki:** `http://localhost:3100`

## Branching & Jira Conventions

- `main`: production-ready tagged releases (`vX.Y.Z`)
- `develop`: staging/integration branch
- Feature branches: `feat/FIN-123-short-description` or `fix/FIN-456-short-description`
- Jira Project: `FIN` (`https://wkdinesh.atlassian.net`)
- Full requirements & architecture: [docs/finova-prd.md](docs/finova-prd.md)
