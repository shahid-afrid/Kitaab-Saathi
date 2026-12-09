# Kitab Saathi

<div align="center">
  <img src="docs/kitab-saathi-readme-banner.svg" alt="A book passing forward to another learner" width="100%" />
</div>

<div align="center">
  <h3>One resource finished. Another learner begins.</h3>
  <p>Kitab Saathi is a community-powered shelf for sharing books, stationery, calculators, devices, and the confidence that comes with having the right material at the right time.</p>
</div>

<div align="center">
  <a href="#run-it">Run it</a> · <a href="#what-the-product-does">What it does</a> · <a href="#the-journey">The journey</a> · <a href="#what-is-next">What is next</a>
</div>

<br />

> **Working MVP, still being improved.** The frontend build passes. The backend needs a configured Maven and MySQL environment for full integration verification.

## What the product does

| Area | Included |
| --- | --- |
| **Put a resource back to work** | List a book, notebook, calculator, school bag, or device with its subject, course, condition, quantity, location, and optional story. |
| **Find the right shelf** | Search by title or subject, filter by category, and receive explainable matches from course, subject, language, category, and available quantity. |
| **Ask without overbooking** | Publish a wanted list or request a resource. Donor acceptance is protected by a transaction-safe quantity check. |
| **Close the loop** | Donor and recipient both confirm a handover before it becomes a completed journey. |
| **Keep the human part** | Recipients can leave a thank-you story, but it is public only with explicit consent. |
| **Grow as a community** | Approved organizations can publish campaigns, while the impact wall counts actual completed handovers. |

## The journey

```text
          A donor lists a resource
                    │
                    ▼
          A seeker finds a match
                    │
                    ▼
             A request is sent
                    │
                    ▼
          The donor makes the call
                    │
                    ▼
       Both sides confirm the handover
                    │
                    ▼
          A learning journey is counted
```

Only completed handovers affect the public impact numbers. A request is not counted as a donation, and an accepted request is not counted as a completed journey.

## Built with deliberate constraints

- Java 17
- Spring Boot
- Spring JDBC with explicit SQL
- MySQL
- React with Vite
- Ordinary CSS
- Gemini API through the Spring Boot backend

The project deliberately avoids JPA/Hibernate, microservices, and a large frontend component framework. The backend uses explicit SQL so a Java learner can follow the path from request to database row and explain it in an interview.

## How the code is arranged

```text
kitab-saathi-backend/
  src/main/java/com/kitabsaathi/
    auth/          registration, login, sessions
    resource/      listings and ownership checks
    request/       requests and quantity-safe acceptance
    handover/      two-sided completion
    matching/      explainable Java matching
    organization/  verification applications
    campaign/      organization campaigns
    admin/         protected moderation overview
    ai/            Smart Saathi / Gemini boundary
  src/main/resources/
    application-example.properties

kitab-saathi-frontend/
  src/main.jsx     React application and user flows
  src/styles.css   responsive visual system

database/
  schema.sql       tables, constraints, foreign keys, indexes
  admin-setup.sql  controlled first-admin provisioning
```

## Run it

### Prepare the shelf

Run [`database/schema.sql`](database/schema.sql) in MySQL. It creates the `kitab_saathi` database and its tables.

Copy [`application-example.properties`](kitab-saathi-backend/src/main/resources/application-example.properties) to `application.properties` and set the local database username and password.

### Start the API

```powershell
cd kitab-saathi-backend
mvn spring-boot:run
```

The API listens on `http://localhost:8080`.

### Start the interface

```powershell
cd kitab-saathi-frontend
npm install
npm run dev
```

The frontend listens on `http://localhost:5173` and uses `http://localhost:8080/api` by default. Set `VITE_API_URL` when the API is hosted elsewhere.

For a production bundle:

```powershell
npm run build
```

## The API at a glance

Public endpoints include:

```text
GET  /api/resources
GET  /api/resources/{id}
GET  /api/campaigns
GET  /api/public/impact
GET  /api/public/stories
```

Authenticated endpoints use `Authorization: Bearer <session-token>`:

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

## Decisions that protect the exchange

- Passwords are stored as BCrypt hashes, never as plain text.
- Admin access is not available through public registration.
- Resource ownership is checked by the backend.
- Request acceptance locks the resource row and guards the available quantity.
- Stories become public only when the recipient gives consent.
- Gemini suggestions are returned for review; Gemini never accepts requests or decides eligibility.
- Database credentials and API keys stay outside committed configuration.

## What has been checked

The frontend production build currently passes:

```text
vite build — passed
```

Run the lightweight project check with:

```powershell
./scripts/verify.ps1
```

See [`QA-CHECKLIST.md`](QA-CHECKLIST.md) for the remaining environment-dependent checks. The backend needs Maven and a configured MySQL instance for its test suite and full request-to-handover verification.

## What is next

This is a working base, not a claim that the product is finished. The next improvements are:

1. Run backend tests against MySQL and verify the full two-account handover flow.
2. Replace browser storage sessions with secure cookie sessions and CSRF protection before launch.
3. Add image upload storage rather than relying on image URLs.
4. Complete moderation screens for reports and organization review.
5. Add deployment configuration and production-origin CORS settings.

## License

No license has been selected yet. Treat the repository as all-rights-reserved until the project owner adds one.

---

README visual and copy cleanup was guided by [Unslop](https://github.com/heydamir/unslop), adapted under CC BY 4.0.

