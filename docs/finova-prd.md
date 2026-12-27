# Finova — v1 Requirements & Architecture Specification (Draft)

> [!NOTE]
> This is the working baseline PRD for **Finova** (`D:\Dev\Finova`). Review each section and approve or request edits before we create the Jira epics/stories and scaffold the repository.

---

## 1. Product Vision & Scope

**Finova** is a multi-tenant cloud SaaS double-entry accounting platform built from scratch for **Sri Lankan SMEs** across:
- Service-based businesses (agencies, consultants, contractors, clinics)
- Trading, retail & wholesale
- Light manufacturing & job costing
- F&B / hospitality

*(In v1, broad industry support is delivered via industry-specific Chart of Accounts templates, flexible service/item categories, and optional **Cost Centers / Departments / Projects** — keeping core accounting clean while deferring heavy operational modules to Phase 2.)*

### v1 MVP vs. Phase 2

| In Scope (v1 MVP) | Out of Scope (Phase 2+) |
|---|---|
| Multi-tenant SaaS, Auth, RBAC (multi-company user membership) | Full Inventory, Warehousing & Purchase Orders |
| Company setup, Fiscal Years & Period Locking | Manufacturing BOM, WIP & Production Costing |
| Multi-currency from day 1 (`LKR` default + `USD`, `EUR`, `GBP`, etc.) | F&B POS integration & recipe costing |
| Chart of Accounts, Double-Entry Journals & Reversals | Payroll, EPF/ETF & APIT |
| Core Reports (Trial Balance, P&L, Balance Sheet — accrual & cash basis) | Direct bank feeds / Open Banking API |
| Sales / AR: Customers, Quotes, Tax Invoices, Credit Notes, Receipts, Aging | Dedicated Accounting Firm multi-client console |
| Purchases / AP: Vendors, Bills, Expenses, Debit Notes, Payments, Aging | Mobile native apps (iOS/Android) |
| Bank/Cash Accounts, Transfers, CSV Import & Reconciliation | Automated recurring billing / payment gateways |
| Sri Lanka Tax Engine: VAT, SSCL, WHT (effective-dated, configurable) | Multi-branch consolidation across separate legal entities |
| IRD-compliant Tax Invoice / Credit Note PDFs & WHT Certificates | |
| Tax Summary Reports, SVAT schedules & RAMIS/e-filing exports | |
| Immutable Audit Trail for financial & permission events | |

---

## 2. Tech Stack & High-Level Architecture

| Component | Technology | Notes |
|---|---|---|
| **Frontend** | Next.js (App Router, RSC + Client Components) + TypeScript | Tailwind CSS + Material UI (via `@mui/material-nextjs` + CSS layer ordering), Axios, TanStack Query (server state), Redux Toolkit (client state where needed), React Hook Form + Zod, Keycloak (OIDC). |
| **Backend** | Java 21 + Spring Boot 3 (REST APIs) | OpenAPI/Swagger (`springdoc-openapi`), Bean Validation, Spring Boot Actuator. |
| **Build Tool** | Apache Maven | Standard `pom.xml` with Maven Wrapper (`mvnw`). |
| **Database** | MySQL 8.4 LTS (InnoDB) | Strict `DECIMAL(19,4)` for money amounts, `DECIMAL(19,6)` for FX and tax rates. **Never** use `FLOAT`/`DOUBLE` for financial values. |
| **ORM** | Spring Data JPA / Hibernate | Explicit fetch strategies, optimistic locking (`@Version`), tenant scoping filter. |
| **Database Migration** | Flyway | Versioned SQL migrations under `src/main/resources/db/migration/`. |
| **Authentication** | Keycloak | OIDC / OAuth2 identity provider (login, email verification, password reset, MFA). |
| **Authorization** | Spring Security | OAuth2 Resource Server validating Keycloak JWTs + Finova per-company RBAC (`Owner`, `Admin`, `Accountant`, `Staff`, `Read-only`). |
| **Cache** | Redis | FX rate caching, tenant/membership permission caching, API rate limiting, idempotency keys, short-lived report caching. |
| **SaaS Storage** | AWS S3 / compatible | Unified S3 client adapter (AWS SDK v2) for receipts, logos, and generated PDFs/exports. |
| **On-Prem Storage** | MinIO | Drop-in S3-compatible object store for local dev and on-prem deployments via config swap. |
| **PDF / Export** | Server-side PDF & CSV/XML generators | OpenPDF / Flying Saucer or HTML-to-PDF for Tax Invoices, Credit Notes, and WHT Certificates; streaming CSV/XML for RAMIS exports. |
| **Deployment** | Docker + Docker Compose | Local dev & self-hosted stack (MySQL 8.4, Redis, Keycloak, MinIO, backend, frontend, observability). |
| **CI/CD** | GitHub Actions | Build, lint, unit + Testcontainers integration tests, Docker image build/publish. |
| **Monitoring** | Prometheus + Grafana | Spring Boot Actuator + Micrometer Prometheus metrics and pre-provisioned Grafana dashboards. |
| **Logging** | Loki | Structured JSON logging (Logback + correlation/tenant IDs) shipped to Loki and queried in Grafana. |
| **Testing** | JUnit 5, Mockito, Testcontainers (MySQL/Redis), Vitest, Playwright | Real MySQL 8.4 container tests for accounting invariants, FX rounding, tax rules, and tenant isolation. |

```mermaid
flowchart LR
    U["SME Users & Accountants (Web Browser)"] --> FE["Next.js App (RSC + Client, TS, Tailwind, MUI)"]
    FE <-->|"OIDC Login / Tokens"| KC["Keycloak"]
    FE -->|"REST / JSON + Bearer JWT"| API["Spring Boot 3 API (Java 21 / Maven)"]
    API --> AUTH["Spring Security (JWT + Tenant RBAC)"]
    API --> DOM["Domain Modules (GL, AR, AP, Bank, Tax, Reports)"]
    DOM --> PDF["PDF & RAMIS Export Engine"]
    DOM --> DB[("MySQL 8.4 LTS (Flyway + JPA)")]
    DOM --> REDIS[("Redis Cache")]
    DOM --> OBJ["Object Storage (AWS S3 / MinIO)"]
    API -.->|"Metrics"| PROM["Prometheus"]
    API -.->|"JSON Logs"| LOKI["Loki"]
    PROM --> GRAF["Grafana"]
    LOKI --> GRAF
```

### Recommended Modular Monolith Structure (`D:\Dev\Finova`)

Start as a **clean modular monolith** (not microservices) so transactions spanning Invoices → Journals → Tax Ledger → Bank Allocations remain strictly ACID inside MySQL.

```text
Finova/
├── backend/                  # Spring Boot 3 (Java 21, Apache Maven)
│   ├── pom.xml
│   ├── src/main/java/com/finova/
│   │   ├── common/           # Money, TenantContext, BaseEntity, StorageAdapter (S3/MinIO), Exceptions, Audit
│   │   ├── iam/              # Keycloak JWT integration, Users, Tenants, Memberships, Spring Security RBAC
│   │   ├── masterdata/       # Company settings, Fiscal years, Currencies, FX rates, CoA, Cost centers, Contacts, Items
│   │   ├── tax/              # Tax codes, effective-dated rates, VAT/SSCL/WHT engine, SVAT, RAMIS exporters
│   │   ├── ledger/           # Journal entries, posting engine, reversals, period locks, Trial Balance/P&L/BS
│   │   ├── sales/            # Quotes, Tax Invoices, Credit Notes, Customer Receipts, AR Aging
│   │   ├── purchases/        # Bills, Expenses, Debit Notes, Vendor Payments, WHT Certificates, AP Aging
│   │   ├── banking/          # Bank/Cash accounts, transfers, CSV imports, reconciliation matching
│   │   └── reporting/        # Accrual & cash-basis query services, PDF/CSV exports
│   └── src/main/resources/db/migration/   # Flyway versioned SQL migrations
├── frontend/                 # Next.js (App Router, RSC + Client Components, TypeScript)
│   └── src/
│       ├── app/              # App Router layouts/pages, theme (MUI + Tailwind), providers
│       ├── components/       # Shared UI components, MUI wrappers, currency inputs, data tables
│       ├── features/         # auth, company, coa, journals, sales, purchases, banking, tax, reports
│       ├── lib/              # Axios client, Zod schemas, TanStack Query config, Keycloak OIDC helpers
│       └── store/            # Redux Toolkit store (global client UI/context state where needed)
├── docs/                     # PRD, API specs, ADR decisions, tax rule specs
├── infra/                    # Dockerfiles, Docker Compose, Keycloak realm export, Prometheus/Grafana/Loki configs
└── .github/workflows/        # GitHub Actions CI/CD pipelines
```

---

## 3. Core Accounting & Security Invariants

These rules are non-negotiable and must be enforced at the service and database levels:

1. **Double-Entry Balance:** Every posted journal entry MUST satisfy `SUM(debit_base) == SUM(credit_base)` down to the smallest currency unit (0.01 rounding handled explicitly via a rounding adjustment account when needed).
2. **Immutability After Posting:** Posted journals, invoices, credit notes, bills, and payments **cannot be deleted or silently edited**. Corrections happen only via void/reversal entries or credit/debit notes, preserving a complete audit trail.
3. **Strict Tenant Isolation:** Every business table includes `tenant_id` (indexed as leading column in composite keys/indexes). A server-side filter resolves the active `tenant_id` from the authenticated membership and prevents cross-tenant reads/writes unconditionally.
4. **Multi-Currency Accuracy:**
   - Every transaction line stores both **transaction currency** (`currency_code`, `debit_txn`, `credit_txn`, `exchange_rate`) and **base/functional currency** (`debit_base`, `credit_base`, in tenant base currency e.g., `LKR`).
   - Settlement at a different FX rate automatically posts **realized FX gain/loss**.
   - End-of-period FX revaluation posts **unrealized FX gain/loss** (auto-reversing option for next period start).
5. **Sequential, Gapless Document Numbering:** Tax invoices, credit notes, debit notes, and WHT certificates use tenant-scoped, prefix/fiscal-year sequences generated safely inside DB transactions (`SELECT ... FOR UPDATE` or dedicated sequence table) so concurrent posts never collide or leave gaps.
6. **Fiscal Period Locking:** Posting dated in a locked/closed period is rejected (except by designated closing entries during year-end close).
7. **Audit Logging:** Track who created, updated, posted, voided, exported, or changed settings/roles, with timestamp, entity type/ID, IP/context, and before/after snapshot where applicable.
8. **Tax Rate Effective Dating:** VAT, SSCL, and WHT rates are stored with `effective_from` / `effective_to` dates and never hardcoded in Java or React. Historical documents always retain the exact tax code, rate, and computed tax snapshot used when posted.

---

## 4. Functional Requirements by Module

### 4.1 Identity, Multi-Tenancy & RBAC
- **Keycloak** handles OIDC/OAuth2 authentication (signup/login, email verification, password reset, MFA/2FA, token refresh).
- **Spring Security** validates Keycloak JWTs as an OAuth2 Resource Server and resolves authorization strictly from Finova's tenant membership tables (preventing stale token privileges on role revocation, with Redis caching + invalidation).
- Single user can belong to **multiple companies (tenants)** and switch active company from the header (`X-Tenant-Id` validated against authenticated memberships).
- Invitations flow with per-company roles:
  - **Owner:** Full control, billing/subscription, delete/deactivate company, manage admins.
  - **Admin:** Company settings, users/roles, fiscal years, all accounting modules.
  - **Accountant:** CoA, journals, period close, reconciliation, tax filings/WHT/SVAT, reports.
  - **Staff:** Draft/issue invoices, record expenses/bills, manage customers/vendors (no period close or role admin).
  - **Read-only:** View dashboards and reports only.

### 4.2 Company Setup & Master Data
- Legal name, trade name, address, phone/email, logo, **TIN**, **VAT registration no**, **SSCL/SVAT status**, financial year start/end (default April–March or January–December configurable), base currency (`LKR`).
- Currency catalog + manual FX rate table (by date/pair) with optional future API sync hook.
- Industry starter **Chart of Accounts** templates (Services, Retail/Trading, Manufacturing, F&B) + custom account CRUD (`Asset`, `Liability`, `Equity`, `Income`, `Expense`, sub-types, bank/control account flags).
- Optional **Cost Centers / Departments / Projects** tag on transaction lines for job costing and F&B/branch P&L slicing.
- Shared **Products & Services** catalog (non-stock in v1: code, name, unit, default sales/purchase account, default tax code, price).

### 4.3 Sri Lanka Tax & Compliance Engine
> [!WARNING]
> **Regulatory Verification Gate:** Before finalizing statutory invoice wording, **SVAT** schedules, and **RAMIS** e-filing export column specifications, we must confirm current Inland Revenue Department (IRD) rules, effective dates (e.g., SVAT transition/abolition status), and official CSV/XML templates with a qualified Sri Lankan tax advisor or the latest IRD circulars.

- **Configurable Tax Codes:** Standard VAT, Zero-rated, Exempt, Out-of-Scope, SSCL, WHT categories (rent, services, interest, royalties, etc.), with effective-dated rates.
- **Tax Calculation Order:** Support tax-inclusive and tax-exclusive pricing, and **compound / cascading tax rules** (e.g., SSCL calculated on base value and optionally included in the VAT taxable base, controlled via configurable rule order).
- **WHT Deduction Tracking:** Track WHT withheld at payment time (or bill/receipt time as configured), post to `WHT Payable` / `WHT Receivable`, generate numbered **WHT Certificates (PDF)** per vendor/period.
- **SVAT Schedules:** Track SVAT-registered customers/vendors, suspended VAT amounts, credit voucher numbers, and schedule exports.
- **Period Tax Summary & RAMIS Exports:** Input VAT vs. Output VAT reconciliation, SSCL summary, WHT schedule, and downloadable CSV/XML export templates mapped to IRD filing structures.

### 4.4 Core Ledger & Financial Reporting
- Manual journal entries (multi-line, attachments, cost centers, multi-currency, draft → posted workflow, reverse action).
- Recurring/memorized journal templates (nice-to-have / stretch in v1).
- Year-end closing wizard (close Income/Expense to Retained Earnings and lock prior period).
- **Core Reports** (filterable by date range, cost center, comparative prior period, **Accrual vs. Cash basis**, exportable to PDF/CSV/Excel):
  - Trial Balance
  - Profit & Loss (Income Statement)
  - Balance Sheet
  - General Ledger / Account Detail Drill-down
  - Realized & Unrealized FX Gain/Loss Report

### 4.5 Sales & Accounts Receivable (AR)
- Customer master (credit terms, TIN/VAT/SVAT status, billing/shipping address, default currency).
- Quotes / Estimates → 1-click convert to Tax Invoice.
- **Tax Invoices & Credit Notes:** Draft → Approved/Posted, IRD-compliant PDF (supplier & buyer TIN/VAT No, tax breakdown, amount in base currency equivalent when invoiced in foreign currency, sequential number).
- Customer Receipts & Payment Allocation (partial payments, overpayments/advances, multi-currency settlement with automatic FX gain/loss, WHT suffered).
- AR Aging Report (Current, 1–30, 31–60, 61–90, 90+ days) & Customer Statement PDF.

### 4.6 Purchases & Accounts Payable (AP)
- Vendor master (TIN/VAT/WHT applicability, bank details, default currency, payment terms).
- Vendor Bills & Quick Expenses (receipt attachment upload, multi-line tax & cost center allocation).
- Debit Notes / Vendor Credits.
- Vendor Payments & Allocation (partial payments, FX gain/loss, **WHT deduction** & automatic link to WHT Certificate generation).
- AP Aging Report & Vendor Statement PDF.

### 4.7 Banking & Cash Reconciliation
- Bank accounts, petty cash, and wallet accounts (linked 1:1 to GL accounts, each with a currency).
- Record deposits, withdrawals, and inter-account transfers (including cross-currency transfers with FX rate).
- **CSV Bank Statement Import** with configurable column mapping per bank (e.g., Commercial Bank, Sampath, HNB, BOC, NTB presets saved as tenant templates) + duplicate line detection.
- Reconciliation workspace: match imported bank lines to recorded payments/receipts/transfers (1-to-1 and many-to-1), create missing bank fee/interest entries inline, lock reconciled statement balance with reconciliation report.

---

## 5. Proposed Jira Backlog Breakdown (Epics)

Once Jira (`twg`) is connected, we can create these epics and break them into sprint-sized stories:

1. **FIN-E1 — Project Setup, CI/CD & Infra:** Repo init, Docker Compose (MySQL 8.4 LTS, Redis, Keycloak, MinIO, Prometheus, Grafana, Loki), Spring Boot 3 (Maven) skeleton, Next.js (App Router, TS, Tailwind, MUI, Axios, TanStack Query, RTK, RHF + Zod) skeleton, Flyway, OpenAPI, S3/MinIO storage adapter, structured logging & Actuator metrics, GitHub Actions CI, baseline test harness.
2. **FIN-E2 — Auth, Multi-Tenancy & RBAC:** Keycloak realm setup, OIDC login flow, Spring Security OAuth2 Resource Server JWT validation, tenant switching (`X-Tenant-Id`), Redis permission cache, invitations, role enforcement, audit log framework.
3. **FIN-E3 — Company Setup & Master Data:** Tenant profile (TIN/VAT), fiscal years, currencies & FX rates, industry CoA templates, cost centers, items/services, customers & vendors.
4. **FIN-E4 — Core Double-Entry Engine & Reports:** Posting engine, invariants, manual journals, reversals, period locking, Trial Balance, P&L, Balance Sheet (accrual & cash basis).
5. **FIN-E5 — Sri Lanka Tax Engine:** Tax codes/effective dates, compound SSCL+VAT calculation, WHT engine & certificates, SVAT tracking, period tax summaries & RAMIS exports.
6. **FIN-E6 — Sales & Accounts Receivable (AR):** Quotes, Tax Invoices, Credit Notes, sequential numbering, IRD PDF templates, customer receipts, FX gain/loss, AR aging & statements.
7. **FIN-E7 — Purchases & Accounts Payable (AP):** Bills, expenses, attachments, Debit Notes, vendor payments with WHT & FX, AP aging & statements.
8. **FIN-E8 — Banking & CSV Reconciliation:** Bank/cash accounts, transfers, CSV importer with bank mappings, reconciliation matching UI, reconciliation summary report.
9. **FIN-E9 — QA Hardening, Security Review & v1 Release:** End-to-end tests, performance & tenant-isolation audit, migration dry-run, staging deployment, UAT checklist, v1.0.0 release notes.

---

## 6. Branching, QA & Release Workflow

- **Git Flow (lightweight):** `main` (production-ready, tagged releases `vX.Y.Z`) ← `develop` (integration/staging) ← `feat/FIN-123-short-desc` / `fix/FIN-456-short-desc`.
- **Commit / PR Convention:** Reference Jira key (`FIN-123: add VAT/SSCL compound tax calculator`), PR checks must pass lint, build, unit + Testcontainers integration tests, and smoke E2E tests.
- **QA Gates before Release:**
  - Balanced ledger invariant tests across multi-currency & tax edge cases (inclusive/exclusive, rounding, partial payments, credit notes, FX gain/loss).
  - Cross-tenant isolation security tests.
  - Accrual vs. cash basis reconciliation checks.
  - Browser verification of key UI workflows (onboarding → invoice → receipt → bank reconcile → P&L/BS → tax report).
- **Release:** Flyway migration check, version bump + changelog, Docker image build, deploy to staging → UAT sign-off → promote to production + close Jira release.

---

## 7. Remaining Open Decisions Before Scaffolding

*(Stack decisions—Maven, Keycloak, Spring Security, Redis, MySQL 8.4 LTS, Flyway, AWS S3 / MinIO, Docker Compose, GitHub Actions, Prometheus + Grafana, and Loki—are now locked in.)*

1. **Deployment Target:** Will SaaS production run on AWS ECS/EKS, a Docker Compose VPS, or another cloud? (Affects deployment workflow and secrets management in GitHub Actions.)
2. **Sri Lanka Compliance Specs:** Do you already have sample IRD Tax Invoice layouts, WHT certificate templates, SVAT schedule formats, or RAMIS CSV/XML specs to attach before we build `FIN-E5` / `FIN-E6`?

*(Confirmed Git repository: `https://github.com/wkdinesh14/Finova-dev.git`, local path: `D:\Dev\Finova`.)*
*(Confirmed Jira project: `https://wkdinesh.atlassian.net` — Project `FIN`, Board `3`.)*
