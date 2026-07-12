# Meridian Platform

Java/Spring Boot microservices rebuild of Meridian Talent OS (ATS + Hire-Train-Deploy). Replaces the `ats-portal` Next.js/Prisma pilot per the approved architecture proposal — see that repo's history for the full rebuild plan.

Multi-tenant (Postgres Row-Level Security, one database per service), Keycloak-authenticated (JWT with a custom `org_id` claim), service-discovery-based (Eureka) microservices behind a single Spring Cloud Gateway edge.

## Service map

| Service | Port | Database | Responsibility |
|---|---|---|---|
| `eureka-server` | 8761 | — | Service registry |
| `api-gateway` | 8085 | — | Single edge entry point, Eureka-aware routing, JWT validation (authorization itself happens per-service) |
| `identity-service` | 8090 | `identity_db` | Organizations, user provisioning, Keycloak admin integration, the source of the `org_id` JWT claim |
| `client-demand-service` | 8091 | `client_demand_db` | Clients, client demand intake, requisitions, cost centers/projects/role taxonomies |
| `candidate-sourcing-service` | 8092 | `candidate_sourcing_db` | Candidate records, bench, talent pools |
| `pipeline-interview-service` | 8093 | `pipeline_interview_db` | Applications through the hiring pipeline, interviews |
| `offer-bgv-service` | 8094 | `offer_bgv_db` | Offers, background verification (BGV) cases, onboarding tasks |
| `htd-service` | 8095 | `htd_db` | Hire-Train-Deploy: batches, training, mock evaluations, RFD, profile shares, deployment, retrospectives |
| `notification-service` | 8096 | `notification_db` | Kafka-driven, per-user notifications sourced from events published by the other services |
| `search-service` | 8097 | — (OpenSearch) | Candidate full-text search, Kafka-driven from `candidate-sourcing-service` — the first service with no Postgres database of its own |
| `analytics-service` | 8098 | `analytics_db` | Cross-pipeline funnel/count read-model, Kafka-driven from five event types across four other services |
| `deployment-service` | 8099 | `deployment_db` | Associate bench (a Kafka read-model, not REST-created), projects, and staffing allocations |
| `performance-service` | 8100 | `performance_db` | Post-hire lifecycle: goals, performance reviews, certifications, career paths, peer recognition |

Infra (via `docker-compose.yml`): Postgres 16 (all service databases, one container, port 5433 on host), Keycloak 25 (realm `meridian`, port 8080), Kafka (KRaft single-node, port 9092), OpenSearch 2.15 (single-node, security plugin disabled for local dev, port 9200), Redis (provisioned, not yet used by any service), MinIO (S3-compatible object storage, provisioned, not yet used).

## Features

### Identity & access (`identity-service`)
- Organizations: full CRUD (create/list/get/update/delete) — `SYS_ADMIN` only
- User provisioning: full CRUD (create/list/get/update role+client+status/deactivate) — creates both the Keycloak identity (credentials, realm role) and the local `AppUser` row (org membership) in one call; publishes a `user-provisioned` event on success — `SYS_ADMIN` only
- `GET /api/identity/me` — resolve the caller's own profile from their JWT (any authenticated user)

### Client & demand (`client-demand-service`)
- Clients: full CRUD, including `accountStatus`/`approvalStatus` fields — a client-account approval workflow, not just a flat account record (`SALES_HEAD`/`BD_MANAGER`)
- Client demand: intake (`BD_MANAGER`/`BDE`, or a **`CLIENT`** raising demand for themselves — the request body's `clientId` is ignored/not trusted for a CLIENT-scoped caller, so one client can't spoof another's identity), recruiting-team assignment (`RC_MANAGER`), cancellation (`BD_MANAGER`/`RC_MANAGER`)
- Requisitions: full CRUD (create/status-transition/update/delete), scoped to a demand (`RC_MANAGER`/`HIRING_MANAGER`)
- Lookup data: cost centers, projects, role taxonomies (full CRUD, `HR_ADMIN`/`RC_MANAGER`, projects also `BD_MANAGER`) — note this `Project` is a lightweight reference table, a different entity from `deployment-service`'s own richer `Project`
- `GET /api/demand/reports/requirement-status?format=csv|json` — requirement counts by status (`HR_ADMIN`/`CHRO`)

### Candidate sourcing (`candidate-sourcing-service`)
- Candidates: full CRUD plus bulk create (with duplicate-skipping) and a dedicated "bench" view (available/unallocated candidates) — `RECRUITER`/`HR_ADMIN`
- **`POST /api/sourcing/candidates/search-by-jd`** — rule-based JD-to-candidate matching, scores and ranks the org's candidates against a pasted JD (mirrors the ats-portal pilot's bulk-search matcher)
- Talent pools: full CRUD plus membership management (add/remove/list members)
- `POST /api/sourcing/organizations/{orgId}/candidates/reindex` — `SYS_ADMIN` backfill trigger for `search-service` (see below)

### Pipeline & interview (`pipeline-interview-service`)
- Applications: submit, status transitions, withdraw, full status-change history per application (`RECRUITER`/`RC_MANAGER`/`HIRING_MANAGER`)
- **`POST /api/pipeline/applications/{id}/screen`** — rule-based resume-vs-JD screening score for a single application
- **Client-facing loop**: `share-with-client` hands an application to the client, then a **`CLIENT`**-scoped caller can call `client-feedback` to record their own outcome/notes on it — the second of `CLIENT`'s three wired mutations platform-wide
- Interviews: scheduling, completion (with outcome/scorecard/candidate NPS), reschedule, cancellation (`RECRUITER`/`HIRING_MANAGER`)
- `GET /api/pipeline/reports/interviews?format=csv|json&from=&to=` — date-ranged interview export (`HR_ADMIN`/`CHRO`)

### Offer, BGV & onboarding (`offer-bgv-service`)
- Offers: full CRUD (create with comp-band breach detection via `compaRatio`/`bandBreach`, update, delete), accept, decline (`RC_MANAGER`/`HIRING_MANAGER`)
- Accepting an offer atomically opens a BGV case seeded with all 8 verification checks (identity, address, education, employment, reference, criminal, watchlist, drug test) and publishes an `offer-accepted` event
- BGV case lookup (by id or by offer) and per-check status updates — `HR_ADMIN`/`SYS_ADMIN` only, the same "only role besides SYS_ADMIN trusted with BGV outcomes" restriction called out in Roles below
- Onboarding tasks: full CRUD and status tracking (`HR_ADMIN`/`RC_MANAGER`)
- `GET /api/offer/reports/offers?format=csv|json&from=&to=` — date-ranged offer export (`HR_ADMIN`/`CHRO`)

### Hire-Train-Deploy (`htd-service`)
The largest module — a full fresher training/deployment lifecycle layered on top of the core ATS pipeline:
- Batches (cohorts) with an RC manager and mentor of record
- Batch resources (a candidate assigned into a batch) driven through a **forward-only** stage machine: `ONBOARDING → TRAINING → MOCK_EVALUATION → RFD → DEPLOYED` (or `EXITED`) — the service rejects any attempt to skip or reverse a stage
- Training records, mock evaluations, interview schedules/evaluations, scrum team assignment
- Onboarding checklist items, resource documents, resume milestones
- RFD (Ready-for-Deployment) marking, profile sharing to client demands, deployment recording — deployment atomically closes out the RFD resource, the batch resource's stage, and publishes a `resource-deployed` event
- Profile shares have their own status lifecycle, and a **`CLIENT`**-scoped caller can update it (`PATCH /api/htd/profile-shares/{id}/status`) — the third of `CLIENT`'s three wired mutations platform-wide, alongside `RC_MANAGER`
- Retrospectives and retrospective action items

### Notifications (`notification-service`)
- Event-driven, not polled: consumes `user-provisioned`, `offer-accepted`, and `resource-deployed` Kafka topics (published by identity, offer-bgv, and htd services respectively) and turns each into a per-recipient notification row
- `GET /api/notifications` — the caller's own notifications; `PATCH /api/notifications/{id}/read`
- Kafka consumer groups mean a message isn't lost if this service is down — it queues in the topic and is processed on recovery (the concrete fix for the pilot's silently-dropping Redis job queue)

### Candidate search (`search-service`)
- Event-driven: consumes the `candidate-created` Kafka topic (published by `candidate-sourcing-service` after every candidate creation) and upserts into an OpenSearch `candidates` index, keyed by candidate ID (idempotent — safe to replay)
- `GET /api/search/candidates?q=&location=&status=` — full-text search across name/email/resume/location, with optional exact-match filters on location and status; `q` is optional (blank `q` lists everything visible to the caller)
- **The `organizationId` filter is applied unconditionally in application code on every query** — OpenSearch has no Postgres-RLS equivalent, so unlike every other service's tenant isolation (a DB-enforced guarantee), this one is enforced by `search-service`'s query-building code being the single choke point. There's no `orgId` request parameter on the endpoint, so a client has no way to even attempt to override it.
- Backfill: `POST /api/sourcing/organizations/{orgId}/candidates/reindex` (SYS_ADMIN, on `candidate-sourcing-service`) republishes a `candidate-created` event for every existing candidate in an org, so candidates created before this service existed become searchable without any special-cased backfill logic on the consumer side

### Analytics & reporting (`analytics-service`)
- A read-model built entirely from events, not a query-time join across service databases: consumes `candidate-created`, `application-created`, `interview-completed`, `offer-accepted`, and `resource-deployed`, upserting a per-org, per-event-type, per-day count (`INSERT ... ON CONFLICT DO UPDATE SET count = count + 1`)
- `GET /api/analytics/summary?from=&to=` — total count per event type over a date range (defaults to the trailing 30 days)
- `GET /api/analytics/funnel?from=&to=` — the same counts relabeled into the five pipeline stages in order (Sourced → Applied → Interviewed → Offered → Deployed), shaped for a dashboard to render directly
- Because Kafka retains topic history and a new consumer group defaults to reading from the earliest offset, `analytics-service` picked up every event ever published on these five topics the moment it first started — not just activity going forward. A new read-model service gets full historical backfill for free from the event log, no separate ETL step needed.
- `pipeline-interview-service` got its first Kafka producer this phase (`application-created` from `ApplicationService.submit`, `interview-completed` from `InterviewService.complete`) — the other three event types were already being published for Notification (3a) and Search (3b) and are simply reused here.

### Deployment & allocation (`deployment-service`)
- The associate registry is a **Kafka read-model, not something created via REST**: consumes `offer-accepted` (published by `offer-bgv-service`) and `resource-deployed` (published by `htd-service`) and upserts an `Associate` row per candidate, tracked through `ACTIVE → ON_BENCH → DEPLOYED / EXITED`
- `GET /api/deployment/associates` — the bench view (read-only)
- Projects: creation and listing (`code`, `name`, `clientId`, start/end dates, `skillsNeeded`, status `ACTIVE/COMPLETED/ON_HOLD`) — a separate, richer entity from `client-demand-service`'s lookup-table `Project` (same name, different service and purpose; worth remembering if the two are ever reconciled)
- Project allocations: create (associate × project, allocation %, billable flag, billing/cost rate, utilization target, approver, notes) and patch (percent, end date, billable, notes)
- Every endpoint is restricted to `SYS_ADMIN`/`HR_ADMIN`
- Frontend: `/dpa` ("Deployment & Allocation")

### Performance & growth (`performance-service`)
The post-hire lifecycle the ats-portal pilot modeled as PKG/LGR, rebuilt here as one plain-CRUD service — no Kafka involvement:
- **Goals** — create/list/update (progress %, status `ACTIVE/COMPLETED/CANCELLED`), scoped to an associate/client/owner with a quarter and KPI type/weight
- **Performance reviews** — create/list: cycle, rating, peer/manager/self scores, client NPS, calibration band, PIP flag, review period, status `DRAFT/IN_PROGRESS/COMPLETED`
- **Certifications** — create/list: name, issuer, validity date, status `ACTIVE/EXPIRED/REVOKED`
- **Career paths** — create/list/update: target role, skill gaps, progress %
- **Recognitions** — create/list: peer-to-peer, giver/receiver/associate, message, points
- Every endpoint is restricted to `SYS_ADMIN`/`HR_ADMIN`/`CHRO` — this is the first (and so far only) mutation surface `CHRO` actually has write access to
- Frontend: `/pkg` ("Performance & Growth")

## Frontend

React 19 + Vite SPA (`frontend/`), Keycloak-authenticated via `react-oidc-context`, TanStack Query for data fetching. Routes map onto the module codes carried over from the ats-portal pilot; the sidebar (`AppShell.tsx`) hides a link entirely if the signed-in user's role can't access that module, and each page additionally self-checks role before rendering rather than trusting nav visibility alone.

| Route | Page | Module | Backend service(s) |
|---|---|---|---|
| `/` | Dashboard | — | `analytics-service` |
| `/candidates/search` | Candidate Search | STA | `search-service` (full-text) + `candidate-sourcing-service` (JD matching) |
| `/clients` | Clients & Demand | DRM | `client-demand-service` |
| `/candidates` | Candidates | STA | `candidate-sourcing-service`, `pipeline-interview-service` (auto-screening against requisition JD) |
| `/pipeline` | Pipeline & Interviews | ISW | `pipeline-interview-service` |
| `/offers` | Offers & BGV | OBO | `offer-bgv-service` |
| `/htd` | Hire-Train-Deploy | HTD | `htd-service` |
| `/dpa` | Deployment & Allocation | DPA | `deployment-service` |
| `/pkg` | Performance & Growth | PKG | `performance-service` |
| `/reports` | Reports (CSV export) | — | `client-demand-service`, `offer-bgv-service`, `pipeline-interview-service` |
| `/admin` | Admin | ADMIN | `identity-service` |

A notification bell in the header (`NotificationsBell.tsx`) surfaces the caller's own rows from `notification-service`.

## Roles

Meridian carries over the ats-portal pilot's 14-role model (`AtsRole` enum, `identity-service`). Every authenticated user can read org-scoped data for anything visible under their tenant (Postgres RLS enforces the tenant boundary on every query regardless of role); the roles below are what additionally gates *mutations* today, service by service. Roles with no mutation gated to them yet are noted as such — they're modeled and provisionable now so they don't require a schema change later, but no service currently restricts a write path to them specifically.

| Role | Who they are | What they do in Meridian today |
|---|---|---|
| **SYS_ADMIN** | Platform administrator | The only role that can create organizations and provision users. Implicitly included in every `@PreAuthorize` check across every service — a superset of every other role's write access. |
| **BD_MANAGER** | Business development manager | Creates clients and client demand; can cancel demand; creates projects (lookup data). |
| **BDE** | Business development executive (junior BD) | Creates client demand — the same intake action as BD_MANAGER, one rung down the org chart. |
| **SALES_HEAD** | Sales leadership | Creates clients (account-level, alongside BD_MANAGER) — the oversight/approval half of client onboarding. |
| **RC_MANAGER** | Recruitment/staffing manager — the most-used role in the system | Assigns demand to a recruiting team; creates and status-transitions requisitions; creates cost centers and role taxonomies; drives offers (create/accept/decline); reviews onboarding tasks; owns almost the entire HTD lifecycle — batches, RFD marking, profile sharing, deployment recording, retrospectives, interview scheduling, action items. |
| **RC_LEAD** | Recruitment team lead | Modeled, not yet wired to any mutation — reserved for RC_MANAGER-adjacent responsibilities as the HTD/requisition modules grow (e.g. team-level oversight without full RC_MANAGER scope). |
| **RECRUITER** | Individual recruiter | Full CRUD (incl. bulk import) on candidates and talent pools; runs JD-to-candidate matching and per-application resume screening; creates/withdraws/shares applications; creates interviews. |
| **HIRING_MANAGER** | Client-side or internal hiring decision-maker | Creates requisitions (alongside RC_MANAGER); creates applications; completes/cancels interviews; drives offers (create/accept/decline) alongside RC_MANAGER. |
| **HR_ADMIN** | HR operations | Creates cost centers, projects, and role taxonomies; creates candidates; reviews and updates onboarding tasks; owns BGV case/check status updates — the only role besides SYS_ADMIN trusted with background-verification outcomes. |
| **MENTOR** | HTD trainer/coach | The HTD "delivery" counterpart to RC_MANAGER's "process" role — owns training records, mock evaluations, interview evaluations, scrum team assignment, onboarding checklist items, resource documents, resume milestones, and retrospectives/action items for the batch resources they mentor. |
| **CHRO** | Chief HR Officer | Full write access (alongside SYS_ADMIN/HR_ADMIN) across the entire Performance & Growth module — goals, reviews, certifications, career paths, recognitions. No write access anywhere else yet. |
| **BU_HEAD** | Business unit head | Modeled, not yet wired to any mutation — reserved for BU-level demand/requisition oversight as reporting depth grows. |
| **ASSOCIATE** | A deployed/trained resource (the "output" of HTD) | Modeled, not yet wired to any mutation — reserved for a future self-service view (e.g. own training/deployment record, own notifications). |
| **CLIENT** | External client-side stakeholder | Has exactly three wired mutations, each scoped so a client can only act as themselves (never trusting a request-body `clientId`): raise their own client demand (`client-demand-service`), record feedback/outcome on an application shared with them (`pipeline-interview-service`), and update the status of an HTD profile share (`htd-service`). Everything else is read-only, scoped by `clientId` beyond org-level RLS. |

## Multi-tenancy & security

- **Auth**: Keycloak issues JWTs; the gateway validates them at the edge, but authorization (`@PreAuthorize`) happens per-service.
- **Tenant claim**: every token carries a custom `org_id` claim (Keycloak protocol mapper + declarative User Profile attribute) and the standard `sub` claim (used directly as the user's identity by `notification-service`).
- **Isolation**: one Postgres database per service, `FORCE ROW LEVEL SECURITY` on every tenant-scoped table, a non-superuser `<service>_app` role at runtime (Postgres superusers bypass RLS unconditionally — the `meridian` owner role is reserved for Flyway migrations only). `notification-service` additionally scopes by `recipient_id` (AND'd with `organization_id`), since notifications are personal, not org-shared.
- **Context propagation**: each service's `TenantContext` component sets `app.current_org` (and, for notifications, `app.current_user`) via transaction-scoped `set_config(..., is_local=>true)` before every query.
- **The one exception**: `search-service`'s OpenSearch index has no RLS equivalent — tenant isolation there is an application-code invariant (an unconditional `organizationId` filter on every query), not a database-enforced one. Worth remembering if this service is ever refactored — that filter is load-bearing.

## Local development

1. Start infra: `docker compose up -d` (Postgres, Redis, Kafka, Keycloak, OpenSearch, MinIO)
2. Build everything: `mvn clean install`
3. Start services in dependency order: `eureka-server` → `api-gateway` → everything else (each depends on Eureka being up; Kafka-consuming services will queue-and-retry if Kafka isn't ready yet)
4. Eureka dashboard: http://localhost:8761
5. Keycloak admin console: http://localhost:8080 (admin/admin), realm `meridian`
6. Gateway routes every service under its own path prefix: `/api/identity/**`, `/api/demand/**`, `/api/sourcing/**`, `/api/pipeline/**`, `/api/offer/**`, `/api/htd/**`, `/api/notifications/**`, `/api/search/**`, `/api/analytics/**`, `/api/deployment/**`, `/api/performance/**`

Every service's `application.yml` reads its environment-dependent values (DB credentials, Keycloak/Kafka/Eureka/OpenSearch endpoints, ports) from `${VAR:default}` placeholders — see root `.env.example`. Plain `java -jar` does **not** auto-load `.env`; source it into the shell first: `set -a && source .env && set +a`, then launch each jar from that same shell. The frontend reads its own `VITE_*` vars from `frontend/.env` (see `frontend/.env.example`) — Vite loads that automatically, no sourcing needed, but the dev server must be restarted to pick up changes.

See each service's `application.yml` for full config. Note: restarting a service after an `application.yml` or route change requires killing and relaunching that service's process — a `mvn clean install` rebuild alone does not hot-reload a running JVM.
