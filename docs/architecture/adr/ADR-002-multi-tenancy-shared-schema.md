# ADR-002 — Multi-tenancy: Shared Database, Shared Schema

| Campo | Valore |
|---|---|
| Stato | Accepted |
| Data | 30 novembre 2026 |
| Ambito | Persistenza e isolamento tenant |
| Riferimenti | Fitora PRD v0.5; ARCHITECTURE.md, sezione 7 |

## Contesto

Fitora deve ospitare più palestre indipendenti, mantenendo separati i rispettivi dati e permessi. L'MVP richiede un modello operativo sostenibile, ma non può sacrificare l'isolamento tra tenant.

## Decisione

Per l'MVP adottare **Shared Database, Shared Schema**:
- un database PostgreSQL condiviso;
- uno schema condiviso;
- i record appartenenti a una palestra sono associati al relativo `gym_id`;
- i dati globali della piattaforma sono distinti concettualmente dai dati tenant-scoped.

Il backend determina l'identità dell'utente da un token validato, verifica la `GymMembership`, il ruolo e l'appartenenza della risorsa al tenant prima di eseguire un'operazione. Il `gymId` ricevuto nell'URL identifica il contesto richiesto, ma non è una prova di autorizzazione.

Il modello dati dovrà preservare la coerenza referenziale tra entità dello stesso tenant. Vincoli, chiavi e indici concreti saranno definiti nell'attività di Database Design.

## Alternative considerate

- **Schema PostgreSQL per tenant:** separazione fisica maggiore a livello di schema, con maggiore complessità di provisioning, migrazioni e gestione.
- **Database per tenant:** isolamento più forte a livello database, ma complessità operativa e costi di gestione più elevati per il perimetro MVP.

## Conseguenze

**Positive**
- Un'unica infrastruttura dati da gestire.
- Provisioning e migrazioni iniziali più semplici.
- Adatto a una piattaforma multi-tenant con controllo applicativo centralizzato.

**Trade-off / attenzioni**
- Un errore di autorizzazione o di filtro può esporre dati di un altro tenant.
- Ogni query tenant-scoped deve essere progettata e verificata con attenzione.
- I test cross-tenant sono obbligatori per la qualità del sistema.

## Opzione non ancora decisa: PostgreSQL Row-Level Security

RLS non è inclusa come decisione di adozione in questo ADR. Sarà valutata come difesa aggiuntiva dopo aver progettato il contesto tenant nelle transazioni e il suo comportamento con il connection pooling. RLS, se adottata, non sostituirà i controlli applicativi.
