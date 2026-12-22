# Fitora — Architecture Overview

| Campo | Valore |
|---|---|
| Versione documento | 0.2 — Baseline aggiornata |
| Data | 22 dicembre 2026 |
| Stato | Baseline architetturale iniziale; alcuni dettagli tecnici restano da validare |
| Prodotto | Fitora (codename temporaneo) |
| Riferimento prodotto | PRD v0.6 |

> **Scopo e stato del documento**  
> Questo documento descrive la direzione architetturale concordata per Fitora. Distingue le decisioni già confermate dalle opzioni e dai dettagli ancora da verificare. Non sostituisce il PRD: il PRD descrive cosa deve fare il prodotto; questo documento descrive come intendiamo strutturare tecnicamente il sistema.

## 1. Obiettivo e ambito

Fitora è progettata come piattaforma gestionale multi-tenant per palestre e centri fitness. L'architettura deve supportare più palestre indipendenti, mantenere isolati i dati e le autorizzazioni, offrire interfacce adeguate agli iscritti e agli operatori e consentire un'evoluzione progressiva del prodotto.

Questa baseline riguarda l'MVP e si basa sulle decisioni del PRD v0.6, sul registro decisionale aggiornato al 22 dicembre 2026 e sulle decisioni architetturali formalizzate negli ADR.

Restano da definire: hosting e cloud provider, topologia di deployment di produzione, schema fisico definitivo e migrazioni di dominio, configurazione crittografica JWT Gem Space, flusso di autenticazione del portale amministrativo esterno, canale di notifica della lista d'attesa e adozione di PostgreSQL Row-Level Security. Il modello logico ERD/Data Model è disponibile come baseline di revisione.

## 2. Architectural Drivers

I driver guidano le scelte tecniche e devono essere verificabili attraverso test o verifiche operative.

| ID | Driver | Priorità | Implicazione architetturale |
|---|---|---|---|
| AD-001 | Multi-tenancy e isolamento | Critica | Contesto palestra esplicito, autorizzazione tenant-scoped e accesso ai dati filtrato lato server. |
| AD-002 | Autenticazione e autorizzazione | Critica | Verifica del token lato backend e applicazione server-side di RBAC e GymMembership. |
| AD-003 | Consistenza delle prenotazioni | Critica | Gestione transazionale e protezione dalla concorrenza sull'ultimo posto disponibile. |
| AD-004 | Abbonamenti e crediti | Alta | Stato dei crediti coerente con prenotazioni, cancellazioni, presenze e No-show. |
| AD-005 | Lista d'attesa | Alta | FIFO, offerta individuale con finestra MVP di 30 minuti e promozione sequenziale. |
| AD-006 | Audit trail | Alta | Tracciamento delle operazioni amministrative rilevanti. |
| AD-007 | Manutenibilità ed evoluzione | Alta | Backend organizzato per moduli funzionali con dipendenze controllate. |
| AD-008 | Integrazione Gem Space | Critica per il rilascio Mini App | Bridge SDK nel contesto Mini App e validazione server-side dei token secondo le specifiche ufficiali. |
| AD-009 | Usabilità mobile | Alta | Interfaccia responsive e flussi adatti all'uso da dispositivi mobili. |

Le priorità sono una valutazione progettuale iniziale e potranno essere riviste dopo la validazione con una palestra cliente.

## 3. System Architecture

### 3.1 Vista logica

L'architettura logica prevede due canali frontend che utilizzano un backend applicativo condiviso. La Member Mini App è il canale iniziale previsto per gli iscritti. Un Admin Web Portal accessibile da browser esterno è mantenuto come canale aggiuntivo per Gym Admin, Instructor e Super Admin; il suo flusso di autenticazione deve essere verificato prima di renderlo operativo.

```mermaid
flowchart TB
    subgraph GS[Ambiente Gem Space]
        IDP[Gem Space Identity Provider]
        MINI[Member Mini App\nReact + TypeScript]
        SDK[Gem Space Bridge SDK]
        IDP --> SDK
        SDK --> MINI
    end

    ADMIN[Admin Web Portal opzionale\nReact + TypeScript\nBrowser esterno]
    API[Fitora Backend\nSpring Boot - Modular Monolith]
    DB[(PostgreSQL\nDatabase e schema condivisi)]

    MINI -->|HTTPS / REST / JSON| API
    ADMIN -->|HTTPS / REST / JSON| API
    API -->|JDBC| DB
    IDP -.->|JWT: dettagli da verificare| API
```

Il diagramma rappresenta i confini logici, non l'infrastruttura fisica di produzione. Il modo in cui il portale esterno ottiene e rinnova un token Gem Space resta da verificare.

### 3.2 Componenti principali

| Componente | Responsabilità |
|---|---|
| Member Mini App | Interfaccia degli iscritti, consultazione calendario, prenotazioni, lista d'attesa e consultazione del proprio abbonamento. |
| Admin Web Portal (opzionale) | Interfaccia browser per le operazioni autorizzate di Gym Admin, Instructor e Super Admin. |
| Gem Space Bridge SDK | Comunicazione della Mini App con l'ambiente Gem Space e recupero delle informazioni/token previsti dallo SDK. |
| Fitora Backend | API, autorizzazione, regole applicative, coordinamento dei moduli e accesso ai dati. |
| PostgreSQL | Persistenza dei dati applicativi e applicazione dei vincoli di integrità. |

### 3.3 Stile architetturale

Il backend sarà un **Modular Monolith**:

- una sola applicazione backend Spring Boot;
- un unico artefatto applicativo distribuibile;
- moduli funzionali separati nel codice;
- responsabilità e dipendenze tra moduli esplicite;
- un database PostgreSQL condiviso per l'MVP.

Non sono previsti microservizi nell'MVP. Un'eventuale estrazione futura di un modulo in un servizio indipendente richiederà una motivazione concreta e una decisione architetturale separata.

## 4. Frontend Architecture e responsabilità

### 4.1 Canali frontend

| Canale | Destinatari | Stato |
|---|---|---|
| Member Mini App | Member | Canale iniziale previsto; eseguito nell'ambiente Gem Space. |
| Admin Web Portal | Gym Admin, Instructor, Super Admin | Canale aggiuntivo previsto; accesso da browser esterno e autenticazione da verificare. |

Le due interfacce utilizzeranno lo stesso backend e le stesse API. La condivisione di componenti o di un singolo codebase React è una scelta implementativa da definire durante la progettazione frontend; non è un requisito architetturale già fissato.

### 4.2 Responsabilità del frontend

- Presentazione dell'interfaccia e navigazione.
- Raccolta delle azioni e dei dati inseriti dall'utente.
- Validazione client-side per migliorare l'esperienza d'uso.
- Gestione dello stato dell'interfaccia e visualizzazione degli esiti.
- Comunicazione con il backend tramite HTTPS e API REST.
- Integrazione con il Bridge SDK nel contesto supportato da Gem Space.

Il frontend **non** è un'autorità di sicurezza: non decide in modo definitivo ruolo, tenant, disponibilità dei posti, idoneità dell'abbonamento o consumo dei crediti. Nascondere un pulsante o disabilitare un controllo non sostituisce l'autorizzazione e la validazione lato server.

## 5. Backend Architecture

### 5.1 Responsabilità del backend

- Verificare i token di autenticazione secondo le specifiche del provider.
- Risolvere l'identità Fitora associata all'identità esterna.
- Determinare e verificare il contesto palestra (`GymMembership`).
- Applicare RBAC e autorizzazioni sulle risorse.
- Eseguire tutte le regole di business e la validazione autorevole.
- Coordinare transazioni e operazioni tra moduli.
- Accedere a PostgreSQL e mantenere l'integrità dei dati.
- Registrare le operazioni che richiedono audit.
- Restituire risposte HTTP coerenti senza esporre dettagli interni o dati di altri tenant.

### 5.2 Organizzazione per feature

Il codice sarà organizzato principalmente per funzionalità (**Package by Feature**), non in cartelle globali contenenti tutti i controller, service o repository.

Struttura logica prevista:

```text
gym-platform-backend/
└── src/main/java/io/github/angeldragon999/gymplatform/
    ├── identity/
    ├── gym/
    ├── member/
    ├── course/
    ├── booking/
    ├── attendance/
    ├── subscription/
    ├── audit/
    └── shared/
```

Responsabilità iniziali dei moduli:

| Modulo | Responsabilità principale |
|---|---|
| `identity` | Identità Fitora, riferimenti all'identità esterna, autenticazione applicativa e risoluzione del principal. |
| `gym` | Palestra/tenant, ciclo di vita e associazioni `GymMembership` con relativi ruoli e stato, da dettagliare nel modello di dominio. |
| `member` | Profilo e dati dell'iscritto nel rispetto della minimizzazione dei dati. |
| `course` | Catalogo dei corsi e lezioni programmate. |
| `booking` | Prenotazioni, cancellazioni, capienza e lista d'attesa FIFO. |
| `attendance` | Registrazione di presenza e assenza. |
| `subscription` | Piani, abbonamenti assegnati e ciclo dei crediti. |
| `audit` | Registrazione delle operazioni amministrative e degli eventi rilevanti. |
| `shared` | Elementi tecnici realmente trasversali e privi di ownership di dominio; non deve diventare un contenitore generico. |

Questa è la suddivisione logica iniziale. I confini e l'ownership di dettaglio saranno raffinati durante la progettazione del dominio e del database.

### 5.3 Struttura interna dei moduli

Ogni modulo utilizzerà solo i livelli necessari. Quando applicabili, la separazione interna potrà seguire:

```text
booking/
├── controller/   # adattatori HTTP
├── dto/          # contratti di input/output
├── service/      # casi d'uso e logica applicativa
├── repository/  # accesso ai dati del modulo
└── entity/       # modello persistente del modulo
```

La struttura interna non autorizza l'accesso diretto ai repository di un altro modulo. Le interazioni tra moduli avverranno tramite servizi, interfacce o contratti applicativi esposti dal modulo proprietario. Le dipendenze dovranno essere orientate e mantenute esplicite.

Esempio: il modulo `booking` può chiedere al modulo `subscription` di riservare un credito tramite un contratto applicativo; non deve manipolare direttamente le entità o il repository interno degli abbonamenti.

### 5.4 Transazioni e consistenza

Le operazioni che modificano insieme prenotazione, capienza e credito devono mantenere uno stato coerente. La strategia concreta di concorrenza (vincoli univoci, locking, isolamento transazionale o combinazioni) sarà definita durante il design del database e l'implementazione dei casi d'uso.

I test dovranno coprire almeno: ultimo posto disponibile richiesto da più utenti, prenotazioni duplicate, riserva/restituzione/consumo dei crediti e promozione FIFO della lista d'attesa.

## 6. Communication Architecture — REST API

### 6.1 Convenzioni

- Modello di comunicazione: client-server.
- API HTTP con stile REST-oriented.
- Trasporto HTTPS negli ambienti distribuiti.
- JSON per i payload applicativi.
- Versionamento iniziale: `/api/v1`.
- Metodi HTTP secondo la semantica dell'operazione (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`).

### 6.2 Contesto palestra nell'URL

Per le risorse operative appartenenti a una palestra, il contesto sarà espresso nel percorso:

```text
/api/v1/gyms/{gymId}/lessons
/api/v1/gyms/{gymId}/lessons/{lessonId}/bookings
/api/v1/gyms/{gymId}/members
```

Il `gymId` identifica il contesto richiesto, **non concede accesso**. Il backend deve verificare che l'utente autenticato abbia una `GymMembership` valida e il ruolo necessario per quella palestra e quella risorsa. Le API globali del Super Admin non devono essere confuse con le API operative tenant-scoped; i relativi percorsi saranno definiti nel design delle API.

### 6.3 Flusso di una richiesta protetta

```mermaid
sequenceDiagram
    participant U as Utente
    participant F as Frontend React
    participant S as Spring Security / API
    participant A as Application Service
    participant D as PostgreSQL
    U->>F: Seleziona palestra e avvia operazione
    F->>S: HTTPS request + Bearer token + gymId nel path
    S->>S: Verifica token e risolve identità
    S->>S: Verifica GymMembership e RBAC
    S->>A: Invoca il caso d'uso autorizzato
    A->>D: Legge/scrive dati tenant-scoped
    D-->>A: Risultato
    A-->>F: Risposta applicativa
    F-->>U: Aggiorna l'interfaccia
```

Il flusso è concettuale. La sequenza precisa dei filtri, dei componenti Spring Security e dei servizi sarà definita nell'implementazione.

## 7. Multi-tenancy e Data Isolation

### 7.1 Strategia scelta

Per l'MVP si adotta **Shared Database, Shared Schema**:

- un'istanza/database PostgreSQL condivisa;
- uno schema condiviso;
- le entità gestionali appartenenti a una palestra sono associate al relativo `gym_id`;
- i dati globali (ad esempio identità globali o configurazioni piattaforma) saranno distinti dai dati tenant-scoped nel modello dati.

### 7.2 Risoluzione del tenant

1. Il client presenta il contesto palestra selezionato, tramite `gymId` nell'URL per le API tenant-scoped.
2. Il backend ricava l'identità dell'utente dal token validato e dalla mappatura Fitora.
3. Il backend verifica l'associazione `GymMembership` e il relativo stato/ruolo.
4. Il backend controlla che la risorsa richiesta appartenga allo stesso tenant.
5. Solo dopo tali controlli esegue l'operazione.

Non si deve usare un ruolo o un'identità dichiarata liberamente dal frontend come fonte di autorizzazione. Il Super Admin ha un perimetro globale limitato alle operazioni di amministrazione piattaforma definite dal PRD; non dispone di accesso ordinario ai dati operativi dei tenant.

### 7.3 Difese richieste

- Tutte le query e le operazioni tenant-scoped devono essere vincolate al tenant autorizzato.
- Il backend deve verificare sia l'associazione dell'utente sia l'appartenenza della risorsa al tenant.
- Il modello relazionale dovrà prevenire riferimenti incoerenti tra record appartenenti a palestre differenti; i vincoli concreti saranno definiti nel database design.
- L'isolamento deve essere verificato con test automatici di lettura e scrittura cross-tenant.

### 7.4 PostgreSQL Row-Level Security

Row-Level Security (RLS) è un'opzione da valutare come ulteriore livello di difesa, non una decisione implementativa già presa. Prima di adottarla occorre progettare come il contesto tenant viene impostato e azzerato in modo sicuro nelle transazioni e con il connection pooling, e verificare il comportamento di ruoli, migrazioni e operazioni amministrative.

## 8. Security Architecture e Trust Boundaries

### 8.1 Principio di fiducia

Il frontend è un client non attendibile. Tutti i dati ricevuti dal client devono essere validati. Il backend è il punto in cui vengono applicate le decisioni di autenticazione, autorizzazione, isolamento tenant e business logic.

### 8.2 Autenticazione e autorizzazione

- Gem Space è l'unico Identity Provider previsto per l'autenticazione dell'MVP (PRD D-020).
- Nel contesto Mini App, il Bridge SDK recupera il token previsto dalla piattaforma e il frontend lo invia al backend come Bearer token.
- Il backend verifica il token prima di accettarne le claim come attendibili.
- Fitora gestisce internamente identità applicativa, ruoli e `GymMembership`.
- Il ruolo è valutato nel contesto della palestra, salvo il ruolo globale Super Admin.
- Il `gymId` e i ruoli eventualmente inviati dal client non sono prove di autorizzazione.

I dettagli di verifica JWT (chiavi, algoritmo, issuer, audience, claim e modalità di discovery/rotazione delle chiavi) non sono specificati qui perché devono essere ricavati dalla documentazione ufficiale Gem Space e validati prima dell'implementazione (PRD Q-012). La procedura per collegare un profilo Fitora creato dal Gym Admin a un'identità Gem Space è ancora aperta (PRD Q-008).

### 8.3 Portale amministrativo esterno

L'Admin Web Portal da browser esterno è un canale aggiuntivo previsto, ma il flusso di autenticazione fuori dalla Mini App non è ancora verificato. L'uso dello stesso IdP Gem Space non implica automaticamente che il Bridge SDK sia disponibile nel browser esterno. Prima di implementare questo canale occorre verificare il flusso ufficialmente supportato da Gem Space. Non è prevista l'introduzione implicita di un secondo Identity Provider.

### 8.4 Controlli di sicurezza

| Area | Baseline / requisito |
|---|---|
| Trasporto | HTTPS negli ambienti distribuiti. |
| Token | Verifica server-side; non registrare token o segreti nei log. |
| RBAC | Autorizzazione server-side, contestuale a `GymMembership`. |
| Tenant isolation | Verifica del tenant sul contesto e sulla risorsa, non solo sul parametro URL. |
| Input | Validazione server-side; la validazione frontend è solo UX. |
| CORS | Allowlist delle origini effettivamente necessarie, non wildcard indiscriminata con credenziali. |
| Error handling | Risposte HTTP appropriate senza stack trace o dettagli interni al client. |
| Audit | Le operazioni amministrative definite dal PRD devono registrare operatore, data/ora, azione e motivazione. |
| Secrets | Segreti e credenziali non devono essere versionati nel repository. |
| Rate limiting | Da valutare e dimensionare in base agli endpoint e all'esposizione. |

### 8.5 Defense in Depth

La sicurezza non deve dipendere da un solo controllo. Backend, vincoli di integrità del database, audit, configurazione dell'ambiente e test lavorano su livelli complementari. RLS può essere valutata come difesa aggiuntiva, senza sostituire i controlli applicativi.

## 9. Integrazione Gem Space

Il frontend Mini App utilizza `@gemspace/gem-bridge-sdk` per interagire con l'ambiente Gem Space. Il README dello SDK esaminato descrive, tra le API rilevanti, `bridge.app.init()`, `bridge.profile.get()`, `bridge.auth.getToken()` e `bridge.app.ready()`.

Il backend accetta il token solo dopo verifica server-side secondo le specifiche ufficiali. Non si devono inventare issuer, audience, algoritmo, chiavi o claim. Il token è a breve durata; il client dovrà richiedere un token valido secondo il flusso supportato dallo SDK.

Da verificare prima del rilascio:
- documentazione ufficiale e modalità di verifica delle chiavi;
- claim e condizioni di validità del JWT;
- gestione di scadenza, rinnovo e indisponibilità dello SDK;
- procedura di collegamento identità Gem Space / Fitora;
- flusso di autenticazione del portale amministrativo esterno;
- requisiti e processo di pubblicazione della Mini App.

## 10. Data Architecture — baseline e stato

Il database scelto per l'MVP è PostgreSQL, con strategia Shared Database, Shared Schema (ADR-002). Il modello logico iniziale è documentato in `docs/database/DATA_MODEL.md` e `docs/database/ERD.md`; non equivale ancora allo schema fisico approvato né a migrazioni già applicate.

Principi da rispettare:
- distinguere dati globali della piattaforma e dati appartenenti a un tenant;
- associare le entità tenant-scoped a un `gym_id`;
- modellare `GymMembership` come associazione tra identità e palestra con ruolo e stato nel contesto;
- usare chiavi e foreign key composte per impedire riferimenti tra record di Gym differenti;
- preservare coerenza referenziale e testare esplicitamente l'isolamento cross-tenant;
- gestire in modo consistente prenotazioni, capienza, waiting list e crediti nelle transazioni;
- mantenere separate le responsabilità di schema evolution (Flyway) e mapping/validazione ORM (Hibernate).

### 10.1 Ambiente locale di sviluppo

La configurazione locale, non destinata a descrivere il deployment di produzione, è già implementata:
- PostgreSQL 18.7 eseguito tramite Docker Compose dal `compose.yaml` nella root del repository;
- immagine `postgres:18.7-bookworm`;
- volume nominato `fitora_postgres_data` per la persistenza dei dati;
- pubblicazione della porta host limitata a `127.0.0.1:5432`;
- database `fitora` e schema applicativo `fitora`;
- DBeaver come client di amministrazione/consultazione e `psql` come client CLI.

Il Named Volume è gestito da Docker e non è collocato nel repository. La persistenza del volume non sostituisce una strategia di backup.

### 10.2 Ruoli database e accesso applicativo

La baseline locale separa le responsabilità PostgreSQL:
- `fitora_admin`: amministrazione iniziale del database; non deve essere utilizzato dal runtime applicativo;
- `fitora_migrator`: proprietario dello schema applicativo e identità usata da Flyway per le migrazioni;
- `fitora_app`: identità usata dal DataSource di Spring Boot per le operazioni applicative.

I privilegi di `fitora_app` sono limitati all'accesso allo schema e ai privilegi DML previsti per gli oggetti creati dal migrator. Questa configurazione è un punto di partenza per lo sviluppo; va riesaminata e hardenizzata prima di un ambiente condiviso o di produzione. Non sono stati stabiliti in questo documento i segreti né le credenziali effettive.

### 10.3 Persistenza Java e migrazioni

Il backend usa Spring Boot 4.1.3 e Java 21. Le dipendenze già introdotte comprendono PostgreSQL JDBC Driver, Spring Data JPA, Spring Boot Flyway Starter e `flyway-database-postgresql`.

- Il DataSource applicativo usa `fitora_app`.
- Flyway usa una connessione separata con `fitora_migrator`.
- Flyway è la fonte versionata per l'evoluzione dello schema.
- Hibernate è configurato con `spring.jpa.hibernate.ddl-auto=validate`; non deve creare o aggiornare automaticamente lo schema.
- Le migrazioni applicative di dominio e le entità JPA non sono ancora state introdotte. La tabella di storico Flyway è stata predisposta; al controllo del 22 dicembre 2026 non risultavano righe di migrazione applicative.

## 11. Deployment e ambienti

La topologia logica attesa per l'MVP comprende:
- build frontend della Member Mini App;
- build frontend dell'Admin Web Portal, se confermato e tecnicamente supportato;
- un deployment backend Spring Boot;
- un database PostgreSQL.

Il provider cloud, l'hosting frontend, il reverse proxy/API gateway, la strategia CI/CD, la gestione degli ambienti, backup, ripristino, monitoraggio e scaling non sono ancora stati scelti. Non devono essere dedotti da questo diagramma logico.

## 12. Testing e verifiche architetturali

La qualità architetturale dovrà essere verificata tramite test, non soltanto documentata.

| Ambito | Verifica attesa |
|---|---|
| Authentication | Token assente, scaduto o non valido rifiutato. |
| RBAC | Ogni ruolo può eseguire solo le operazioni consentite nel proprio contesto. |
| Tenant isolation | Accessi cross-tenant in lettura e scrittura negati. |
| Booking consistency | Richieste concorrenti sull'ultimo posto non superano la capienza. |
| Duplicate booking / rebooking | È consentita al massimo una Booking `CONFIRMED` per Member/Lesson; una Booking cancellata resta nello storico e il rebooking crea un nuovo record (D-024). |
| Credit lifecycle | Riserva, restituzione e consumo non producono saldi incoerenti. |
| Waiting list | FIFO, offerta individuale e timeout MVP di 30 minuti rispettati. |
| Audit | Le operazioni amministrative richieste e le correzioni Attendance registrano operatore, timestamp, azione e motivazione secondo il requisito. |

La strategia concreta dei test unitari, di integrazione e di sistema sarà definita durante l'implementazione.

## 13. Stato dell'implementazione iniziale e prototipi formativi

Il backend corrente contiene un bootstrap Spring Boot e alcuni endpoint dimostrativi realizzati durante il percorso formativo (`ApiInfoController`, `MemberController`, relativi DTO e `ApiInfoService`). Questi componenti verificano l'avvio dell'applicazione, il flusso HTTP/JSON, la Dependency Injection e la validazione.

Questi endpoint **non costituiscono ancora i moduli di dominio definitivi** e non devono essere considerati implementazione delle funzionalità Member/Booking di produzione. Saranno gradualmente rifattorizzati o rimossi quando verranno introdotti i primi vertical slice nell'organizzazione Package by Feature.

Stato rilevato al 22 dicembre 2026:
- Java 21 e Spring Boot 4.1.3;
- Maven Wrapper presente e utilizzabile;
- dipendenze JDBC PostgreSQL, Spring Data JPA e Flyway configurate;
- PostgreSQL 18.7 avviato localmente via Docker Compose e raggiungibile da DBeaver;
- Spring Boot avviato correttamente contro il database `fitora`; Hibernate ha inizializzato la `EntityManagerFactory`;
- Flyway ha raggiunto il database; non sono ancora presenti migrazioni di dominio;
- nessuna entità o repository di dominio è ancora stata implementata; il modello logico è in revisione.

`GymPlatformBackendApplicationTests` è il test iniziale di caricamento del contesto Spring; non rappresenta ancora una suite completa di test funzionali o di integrazione. `http-requests-test/member.http` contiene richieste HTTP per verifiche manuali e non è eseguito automaticamente da Maven.

La directory Maven `target/` contiene artefatti generati (classi compilate, JAR e report) e deve rimanere esclusa dal versionamento Git tramite `.gitignore`.

## 14. Decisioni architetturali e riferimenti

Le decisioni principali sono tracciate nei seguenti Architecture Decision Record (ADR):

- [ADR-001 — Modular Monolith e Package by Feature](adr/ADR-001-modular-monolith.md)
- [ADR-002 — Shared Database, Shared Schema](adr/ADR-002-multi-tenancy-shared-schema.md)
- [ADR-003 — REST API e contesto palestra nell'URL](adr/ADR-003-rest-api-tenant-context.md)
- [ADR-004 — Gem Space come Identity Provider](adr/ADR-004-gem-space-identity-provider.md)
- [ADR-005 — Canali frontend](adr/ADR-005-frontend-channels.md)
- [ADR-006 — Ambiente locale PostgreSQL con Docker Compose](adr/ADR-006-local-postgresql-docker-compose.md)
- [ADR-007 — Migrazioni Flyway e validazione Hibernate](adr/ADR-007-flyway-hibernate-schema-management.md)

Le decisioni ADR non risolvono automaticamente le questioni di prodotto aperte nel PRD v0.6. In caso di modifica, aggiornare l'ADR interessato e verificare la coerenza con PRD, Scope e Decision Log.

## 15. Questioni aperte e dipendenze

| Riferimento | Questione | Impatto |
|---|---|---|
| PRD Q-008 | Associazione sicura tra profilo Fitora e identità Gem Space. | Bloccante per autenticazione end-to-end. |
| PRD Q-011 | Canale di avviso per l'offerta della lista d'attesa con scadenza 30 minuti. | Bloccante per waiting list end-to-end. |
| PRD Q-012 | Specifiche JWT, chiavi, claim e pubblicazione Gem Space. | Bloccante per integrazione e rilascio. |
| PRD Q-014 | Provisioning palestra e primo Gym Admin. | Onboarding tenant. |
| PRD Q-021 | Canale amministrativo esterno e sua autenticazione. | Frontend e accesso degli operatori. |
| Progettazione | Ownership definitiva di alcuni oggetti e contratti tra moduli. | Modularità e modello dati. |
| Progettazione | Adozione o meno di PostgreSQL RLS. | Difesa aggiuntiva per isolamento tenant. |
| Progettazione | Hosting, rete, CI/CD, backup, monitoraggio e ripristino. | Deployment e operatività. |

## 16. Cronologia delle revisioni

| Versione | Data | Modifiche |
|---|---|---|
| 0.1 | 30/11/2026 | Prima baseline architetturale: system view, responsabilità frontend/backend, Modular Monolith, API REST, multi-tenancy, security boundaries, integrazione Gem Space, stato dei prototipi e ADR iniziali. |
| 0.2 | 22/12/2026 | Allineata la data architecture al modello logico ERD/Data Model; documentati ambiente locale Docker/PostgreSQL, ruoli database, Flyway/Hibernate e stato reale dell'implementazione; aggiunti ADR-006 e ADR-007. |
