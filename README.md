# Kitab Saathi

### Pass knowledge forward

Kitab Saathi helps people put useful learning resources back into circulation. A student can list a textbook, notebook, calculator, or device; another student can find it, request it, and complete a handover.

The product is built around a simple idea: a resource that finished one learner's journey can begin another's.

> **Current state:** working MVP under active improvement. The React frontend builds successfully; backend integration still needs a configured Maven and MySQL environment before production deployment.

## What is here

| Area | Included |
| --- | --- |
| Accounts | Registration, login, BCrypt password hashing, database-backed sessions, profiles |
| Resource shelf | Listings, search, category filters, ownership checks, availability quantities |
| Requests | Wanted lists, resource requests, donor decisions, duplicate-request protection |
| Handover | Donor and recipient confirmation, completion state, contribution history |
| Community | Consent-controlled stories, public impact numbers, active organization campaigns |
| Matching | Java scoring by course, subject, language, category, quantity, and location context |
| Organizations | Registration, verification workflow, campaign publishing |
| Administration | Protected overview metrics and organization review endpoints |
| Smart Saathi | Backend-only Gemini integration with review-before-save suggestions and graceful fallback |

## The experience

```text
List a resource  →  Find a match  →  Request it
                                      ↓
                         Donor accepts or rejects
                                      ↓
                 Both sides confirm the handover
                                      ↓
                     A learning journey is recorded
```

Only completed handovers affect the public impact numbers. A request is not counted as a donation, and an accepted request is not counted as a completed journey.

## Technology

- Java 17
- Spring Boot
- Spring JDBC with explicit SQL
- MySQL
- React with Vite
- Ordinary CSS
- Gemini API through the Spring Boot backend

The project deliberately avoids JPA/Hibernate, microservices, and a large frontend component framework. The code is intended to stay readable for a Java learner explaining it in an interview.

## Repository map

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

## Run locally

### 1. Prepare MySQL

Run [`database/schema.sql`](database/schema.sql) in MySQL. It creates the `kitab_saathi` database and its tables.

Copy [`application-example.properties`](kitab-saathi-backend/src/main/resources/application-example.properties) to `application.properties` and set the local database username and password.

### 2. Start the backend

```powershell
cd kitab-saathi-backend
mvn spring-boot:run
```

The API listens on `http://localhost:8080`.

### 3. Start the frontend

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

## API shape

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

## Safety decisions

- Passwords are stored as BCrypt hashes, never as plain text.
- Admin access is not available through public registration.
- Resource ownership is checked by the backend.
- Request acceptance locks the resource row and guards the available quantity.
- Stories become public only when the recipient gives consent.
- Gemini suggestions are returned for review; Gemini never accepts requests or decides eligibility.
- Database credentials and API keys stay outside committed configuration.

## Verification

The frontend production build currently passes:

```text
vite build — passed
```

Run the lightweight project check with:

```powershell
./scripts/verify.ps1
```

See [`QA-CHECKLIST.md`](QA-CHECKLIST.md) for the remaining environment-dependent checks. The backend needs Maven and a configured MySQL instance for its test suite and full request-to-handover verification.

## Roadmap

This is an honest working base, not a claim of final product completion. The next improvements should include:

1. Run backend tests against MySQL and verify the full two-account handover flow.
2. Replace browser storage sessions with secure cookie sessions and CSRF protection before launch.
3. Add image upload storage rather than relying on image URLs.
4. Complete moderation screens for reports and organization review.
5. Add deployment configuration and production-origin CORS settings.

## License

No license has been selected yet. Treat the repository as all-rights-reserved until the project owner adds one.

---

README visual and copy cleanup was guided by [Unslop](https://github.com/heydamir/unslop), adapted under CC BY 4.0.

