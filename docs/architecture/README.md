# Fitora — Documentazione architetturale

Questa cartella raccoglie la baseline architetturale e le decisioni tecniche (ADR) del progetto Fitora.

## Architettura

- `ARCHITECTURE.md` — vista logica, responsabilità dei componenti, API, Modular Monolith, multi-tenancy, sicurezza, integrazioni, data architecture, ambiente locale e stato implementativo.

## Architecture Decision Records

- `adr/ADR-001-modular-monolith.md` — Modular Monolith e Package by Feature.
- `adr/ADR-002-multi-tenancy-shared-schema.md` — Shared Database, Shared Schema.
- `adr/ADR-003-rest-api-tenant-context.md` — API REST e Gym ID nel percorso.
- `adr/ADR-004-gem-space-identity-provider.md` — Gem Space come Identity Provider dell'MVP.
- `adr/ADR-005-frontend-channels.md` — Member Mini App e Admin Web Portal aggiuntivo.
- `adr/ADR-006-local-postgresql-docker-compose.md` — PostgreSQL locale tramite Docker Compose e named volume.
- `adr/ADR-007-flyway-hibernate-schema-management.md` — Flyway per le migrazioni e Hibernate in modalità `validate`.

## Documentazione correlata

- `../product/PRD.md` — requisiti funzionali, regole di business e questioni aperte.
- `../product/SCOPE.md` — perimetro MVP.
- `../product/DECISIONS_AND_OPEN_QUESTIONS.md` — registro autorevole delle decisioni e delle questioni aperte.
- `../database/ERD.md` — modello relazionale logico.
- `../database/DATA_MODEL.md` — attributi, vincoli e proposte del modello dati.
- `../project/BACKLOG.md` — roadmap e work item del progetto.

## Stato

I documenti distinguono decisioni approvate, baseline implementativa e proposte ancora da validare. Il registro `DECISIONS_AND_OPEN_QUESTIONS.md` è la fonte autorevole per lo stato delle decisioni. Il board mantiene lo stato operativo corrente delle issue.
