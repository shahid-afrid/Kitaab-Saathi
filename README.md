# Kitab Saathi

Kitab Saathi is a community-powered educational resource sharing platform: **Pass Knowledge Forward.**

## Project structure

- `kitab-saathi-backend` — Java 17, Spring Boot, Spring JDBC REST API.
- `kitab-saathi-frontend` — React and ordinary CSS user interface.
- `database/schema.sql` — MySQL schema and indexes.

## Development status

The application is being built in milestone commits. The current commit establishes the foundation and database contract; later commits add the API and user journeys.

## Configuration

Copy `kitab-saathi-backend/src/main/resources/application-example.properties` to `application.properties` and provide local MySQL credentials. Secrets are intentionally not committed.

