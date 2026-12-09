# Kitab Saathi backend

## Run locally

1. Create a MySQL database with `database/schema.sql`.
2. Copy `src/main/resources/application-example.properties` to `application.properties`.
3. Set the database credentials and, optionally, `kitab-saathi.gemini-api-key`.
4. Run `mvn spring-boot:run` from this directory.

The API is served at `http://localhost:8080`. Public routes do not require a session; routes that change user data require `Authorization: Bearer <token>`.

The first admin must be provisioned directly in MySQL by a trusted operator; public registration always creates a regular `USER` account.
