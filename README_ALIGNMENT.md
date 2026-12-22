# Fitora — Documentazione allineata al 22 dicembre 2026

Questa cartella contiene una copia revisionata della documentazione da integrare nel repository Fitora. I file originali caricati dal proprietario non sono stati sovrascritti.

## Struttura da copiare nel repository

La struttura riproduce le directory `docs/` del repository:

```text
docs/
├── product/
├── architecture/
│   └── adr/
├── database/
└── project/
```

## Cosa è stato allineato

- PRD e Scope: D-024–D-028 riflessi nei requisiti, nelle regole e nelle questioni chiuse.
- Registro decisioni: aggiunte D-029–D-031 per configurazione Docker/PostgreSQL locale, gestione schema Flyway/Hibernate e separazione ruoli PostgreSQL.
- Data Model ed ERD: rebooking, waiting-list re-entry, Member separato da Identity, correzioni Attendance e vincoli Subscription allineati.
- Architecture: modello dati ora presente come baseline logica; documentato lo stato reale del backend e l'ambiente di sviluppo locale.
- ADR: aggiunti ADR-006 e ADR-007 per le decisioni tecniche già adottate.
- Backlog: aggiornato lo snapshot del board al 22/12/2026 e distinto il lavoro implementato localmente dalle issue follow-on non ancora mappate.
- Glossario e README architetturale aggiornati per riflettere i concetti e i riferimenti attuali.

## Punti volutamente lasciati aperti

Non sono stati trasformati in decisioni i seguenti elementi: strategia UUID definitiva; dati personali minimi Member (Q-018); lifecycle GymMembership (Q-019); campi/stati/validità dettagliati Subscription (Q-003); provisioning iniziale Gym/Admin (Q-014); linking Gem Space (Q-008); specifiche JWT e Mini App (Q-012); lezioni ricorrenti (Q-009); canale offerta waiting list (Q-011); effetto late-cancel/no-show sui piani temporali (Q-015); scelta frontend amministrativo/autenticazione (Q-021); definizione finale di CreditMovement e AuditEvent; RLS; deployment/hosting/backup di produzione.

## Importante prima del primo dominio Flyway V1

Il `DATA_MODEL.md` e l'`ERD.md` restano un modello logico, non uno schema fisico approvato. Le prime migrazioni devono attendere la risoluzione o l'esplicita esclusione dei campi e dei lifecycle che impattano le tabelle da creare. Le proposte `CreditMovement` e `AuditEvent` non sono state promosse a decisioni definitive.

## Stato operativo non modificato da questa revisione

Questa consegna aggiorna solo documentazione Markdown. Non modifica `pom.xml`, `application.properties`, `compose.yaml`, `.env`, il database, le issue del board o il repository remoto. Dopo aver copiato e revisionato i file, il proprietario dovrà eseguire i commit e il push.
