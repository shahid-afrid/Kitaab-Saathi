# Kitab Saathi release handoff

The 25 milestone commits cover the project foundation, MySQL schema, JDBC backend, React design system, authentication, profiles, resources, wanted lists, requests, quantity safety, matching, handovers, dashboards, organizations, campaigns, admin controls, Gemini integration, stories, impact metrics, security configuration, testing, and release documentation.

## Known launch work

- Run the backend with Maven against a real MySQL instance.
- Provision the first administrator using `database/admin-setup.sql`.
- Configure the Gemini API key only on the backend.
- Replace local-origin CORS with the deployed frontend origin.
- Complete two-account browser testing for request acceptance and handover confirmation.

## Git handoff

Every milestone has its own commit with a sentence describing the work. The final push is intentionally performed only after this release commit and the verification checks pass.
