<div align="center">
  <img src="docs/kitab-saathi-readme-banner.svg" alt="A book passing forward to another learner" width="100%" />

  <h1>Kitab Saathi</h1>
  <p><strong>Pass knowledge forward.</strong></p>
  <p>A trusted exchange for educational resources that still have a journey left.</p>

  <a href="#run-locally">Run locally</a> ·
  <a href="#product-surface">Product surface</a> ·
  <a href="#architecture">Architecture</a> ·
  <a href="#release-readiness">Release readiness</a>
</div>

<br />

| Project status | Frontend | Backend | Data |
| --- | --- | --- | --- |
| Working MVP · active development | React + Vite build passes | Spring Boot + JDBC | MySQL schema included |

> Kitab Saathi connects people who have useful learning material with students, schools, colleges, NGOs, and communities who can use it next. It is not a marketplace: the exchange is built around access, trust, and a completed handover.

## The product surface

### A resource has a journey

```text
LISTED  →  REQUESTED  →  ACCEPTED / RESERVED  →  HANDED OVER  →  COMPLETED
                                                        │
                                                        └── recipient may share a story
```

The platform only counts completed handovers in its impact metrics. This keeps the public story tied to real records instead of optimistic counters.

### Built for four kinds of participation

| Participant | What they can do |
| --- | --- |
| **Learner** | Browse resources, publish a wanted list, request material, confirm collection, share a thank-you story |
| **Donor** | List resources, write the story behind a book, review requests, confirm the handover |
| **Organization** | Apply for verification, publish approved campaigns, share resources at community scale |
| **Administrator** | Review organizations, inspect activity, manage platform trust and moderation |

### Product capabilities

<table>
  <tr>
    <td width="50%"><strong>The shared shelf</strong><br />Searchable listings for textbooks, notebooks, stationery, calculators, bags, devices, and exam material.</td>
    <td width="50%"><strong>Quantity that holds up</strong><br />Requests are checked and accepted inside a transaction so the last copy cannot be promised twice.</td>
  </tr>
  <tr>
    <td><strong>Matching with reasons</strong><br />Java scores course, subject, language, category, location context, and available quantity.</td>
    <td><strong>Smart Saathi</strong><br />Gemini can suggest categories and descriptions. Suggestions return for review; they never make eligibility or acceptance decisions.</td>
  </tr>
  <tr>
    <td><strong>Human connection</strong><br />Donors can leave a note behind the book. Recipients can publish a story only after giving consent.</td>
    <td><strong>Real impact</strong><br />The impact wall, campaigns, and public stories read from completed platform records.</td>
  </tr>
</table>

## Architecture

```mermaid
flowchart LR
  A[React interface] -->|REST / JSON| B[Spring Boot API]
  B --> C[(MySQL)]
  B --> D[Gemini API]
  B --> E[Session and permission checks]
```

The code stays intentionally direct: controllers receive requests, services hold business rules, and JDBC DAOs keep SQL visible. There is no JPA/Hibernate layer, no microservice split, and no extra infrastructure hiding the important decisions.

### Technology contract

| Layer | Choice | Why it is here |
| --- | --- | --- |
| Interface | React, Vite, ordinary CSS | A responsive product surface without a large UI framework |
| API | Java 17, Spring Boot | Clear boundaries for authentication and business rules |
| Persistence | MySQL, Spring JDBC | Explicit queries, constraints, indexes, and transaction control |
| Assistance | Gemini through the backend | Useful suggestions without exposing the key or delegating trust decisions |

## Repository map

```text
kitab-saathi-backend/
├── src/main/java/com/kitabsaathi/
│   ├── auth/             registration, login, sessions
│   ├── resource/         listings and ownership checks
│   ├── request/          requests and quantity-safe acceptance
│   ├── handover/         two-sided completion
│   ├── matching/         explainable matching rules
│   ├── organization/     verification applications
│   ├── campaign/         approved organization campaigns
│   ├── admin/            protected overview and review routes
│   └── ai/               Smart Saathi / Gemini boundary
├── src/main/resources/   application example configuration
├── src/test/             backend regression tests
├── database/
│   ├── schema.sql        normalized tables and constraints
│   └── admin-setup.sql   trusted first-admin provisioning
└── kitab-saathi-frontend/
    ├── src/main.jsx      React application and user flows
    └── src/styles.css    responsive visual system
```

## Run locally

### 1. Create the database

Run [`database/schema.sql`](database/schema.sql) in MySQL. It creates the `kitab_saathi` database, tables, foreign keys, checks, and search indexes.

Copy [`application-example.properties`](kitab-saathi-backend/src/main/resources/application-example.properties) to `application.properties` and set the local database credentials. Keep the real file uncommitted.

### 2. Start the API

```powershell
cd kitab-saathi-backend
mvn spring-boot:run
```

The API runs at `http://localhost:8080`.

### 3. Start the interface

```powershell
cd kitab-saathi-frontend
npm install
npm run dev
```

The interface runs at `http://localhost:5173` and calls `http://localhost:8080/api` by default. Set `VITE_API_URL` when the API has another origin.

For a production bundle:

```powershell
npm run build
```

## API entry points

Public:

```text
GET  /api/resources
GET  /api/resources/{id}
GET  /api/campaigns
GET  /api/public/impact
GET  /api/public/stories
```

Authenticated with `Authorization: Bearer <session-token>`:

```text
POST /api/auth/register
POST /api/auth/login
GET  /api/profile
POST /api/resources
POST /api/wanted
POST /api/requests/resource/{resourceId}
PUT  /api/requests/{id}/decision?decision=accept
POST /api/handovers/{id}/confirm
POST /api/ai/suggest
```

## Trust and security decisions

- Passwords are BCrypt-hashed before storage.
- Public signup always creates a regular user; admin access is provisioned separately.
- Backend ownership checks protect profiles, listings, requests, and handovers.
- Resource acceptance locks the row and guards `available_quantity`.
- Duplicate active requests are rejected.
- Stories are public only when the recipient explicitly consents.
- Gemini keys stay on the backend and failures leave the core product usable.
- Database credentials stay outside committed source code.

## Release readiness

### Verified in this repository

- Frontend production build passes with `npm run build`.
- MySQL schema includes foreign keys, checks, timestamps, and search indexes.
- Authentication uses BCrypt and database-backed sessions.
- Request acceptance has a transaction boundary and quantity guard.
- Impact counts are based on completed records.
- Admin and organization routes require backend permission checks.

### Still required before a production launch

- Run the Spring Boot test suite with Maven and a live MySQL instance.
- Test the complete two-account flow: list → request → accept → confirm → story.
- Replace browser-storage sessions with secure cookies and CSRF protection.
- Replace image URLs with controlled image storage and moderation.
- Change local CORS to the deployed frontend origin.
- Configure and verify Gemini with a real key and rate/error handling.

See [`QA-CHECKLIST.md`](QA-CHECKLIST.md) for the current checklist and [`RELEASE.md`](RELEASE.md) for the handoff notes.

## Credits

- Product, implementation, and Kitab Saathi banner artwork: this repository.
- Interface typefaces: [DM Sans](https://fonts.google.com/specimen/DM+Sans) and [Fraunces](https://fonts.google.com/specimen/Fraunces), served from Google Fonts during development.

## Ownership & license

Copyright © 2026 **S. Md. Shahid Afrid**. All rights reserved.

No open-source license has been selected yet. Until the project owner adds one, treat the repository as all-rights-reserved.

<br />

<div align="center">
  <sub>Developed with <span aria-label="love">♥</span> by <strong>S. Md. Shahid Afrid</strong></sub>
  <br />
  <sub>Built to help one learner open the next chapter for another.</sub>
</div>
