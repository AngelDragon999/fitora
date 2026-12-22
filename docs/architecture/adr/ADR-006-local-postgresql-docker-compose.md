# ADR-006 — Ambiente locale PostgreSQL con Docker Compose

| Campo | Valore |
|---|---|
| Stato | Accepted |
| Data | 22 dicembre 2026 |
| Ambito | Ambiente locale di sviluppo e database |
| Riferimenti | ADR-002; ARCHITECTURE.md, sezioni 10 e 11; D-029 |

## Contesto

Il backend Fitora richiede PostgreSQL per lo sviluppo e i test locali. Installare e mantenere il server DBMS direttamente su ogni workstation introdurrebbe differenze di versione e configurazione e legherebbe il ciclo di vita del database a quello del sistema host.

## Decisione

Per lo sviluppo locale, eseguire PostgreSQL tramite Docker Compose con:
- immagine PostgreSQL `18.7-bookworm`;
- servizio Compose `db` e container `fitora-postgres`;
- named volume `fitora_postgres_data` per i dati persistenti;
- porta pubblicata solo su loopback host `127.0.0.1:5432`;
- credenziali fornite tramite `.env`, escluso da Git, con `.env.example` versionato.

DBeaver è utilizzato come client grafico e `psql` resta disponibile come client CLI. Il volume è gestito da Docker e non deve essere collocato nel repository.

## Alternative considerate

- Installazione nativa di PostgreSQL su Windows.
- Bind mount di una directory del repository/host per i file dati.
- Database per tenant o schema per tenant (non pertinenti alla scelta dell'ambiente locale; la strategia dati MVP resta ADR-002).

## Conseguenze

**Positive**
- Ambiente locale riproducibile e avviabile tramite Compose.
- Versione del DBMS dichiarata nel file di configurazione.
- Separazione tra ciclo di vita del container e persistenza dei dati tramite named volume.
- Esposizione della porta limitata al computer locale.

**Trade-off / attenzioni**
- Il volume non è un backup: serve una procedura separata di backup/ripristino.
- Docker Desktop/WSL2 diventano prerequisiti per lo sviluppo locale su Windows.
- Questa configurazione non definisce il deployment o l'esposizione di produzione.
- Tag e patch dell'immagine devono essere aggiornati con verifica di compatibilità e backup preventivo dei dati.
