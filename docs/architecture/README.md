# Fitora — Architecture Documentation v0.1

Questa cartella contiene la prima baseline della documentazione architetturale di Fitora.

## File
- `ARCHITECTURE.md` — vista generale, responsabilità dei componenti, API, modularità, multi-tenancy, sicurezza, integrazioni, deployment e verifiche.
- `adr/ADR-001-modular-monolith.md` — stile Modular Monolith e organizzazione Package by Feature.
- `adr/ADR-002-multi-tenancy-shared-schema.md` — strategia Shared Database, Shared Schema.
- `adr/ADR-003-rest-api-tenant-context.md` — API REST e Gym ID nel percorso.
- `adr/ADR-004-gem-space-identity-provider.md` — Gem Space come Identity Provider dell'MVP.
- `adr/ADR-005-frontend-channels.md` — Member Mini App e Admin Web Portal aggiuntivo.

## Stato
I documenti distinguono le decisioni approvate dalle opzioni e dai dettagli tecnici ancora da validare. Le questioni aperte del PRD v0.5 restano aperte e non vengono risolte implicitamente da questa documentazione.

## Collocazione nel repository
Copiare il contenuto della cartella `architecture/` in `docs/architecture/` del repository Fitora. Il README può essere mantenuto come `docs/architecture/README.md`.
