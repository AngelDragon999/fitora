# ADR-007 — Migrazioni Flyway e validazione Hibernate

| Campo | Valore |
|---|---|
| Stato | Accepted |
| Data | 22 dicembre 2026 |
| Ambito | Evoluzione schema PostgreSQL e persistenza Java |
| Riferimenti | ADR-002; DATA_MODEL.md; ARCHITECTURE.md, sezione 10; D-030 e D-031 |

## Contesto

Lo schema PostgreSQL deve evolvere in modo tracciabile e riproducibile tra ambienti. La generazione automatica dello schema da parte dell'ORM, se usata insieme a migrazioni SQL indipendenti, può produrre divergenze e rendere meno controllabili le modifiche strutturali.

## Decisione

- Flyway gestisce le migrazioni versionate SQL ed è la fonte di verità eseguibile per l'evoluzione dello schema.
- Hibernate/JPA usa `spring.jpa.hibernate.ddl-auto=validate`: valida la compatibilità dei mapping persistenti con lo schema, ma non crea o aggiorna automaticamente le tabelle.
- Flyway usa credenziali separate da quelle del DataSource applicativo.
- Nel baseline di sviluppo PostgreSQL, `fitora_migrator` è l'identità di migrazione e `fitora_app` è l'identità runtime dell'applicazione; `fitora_admin` è riservato all'amministrazione e non viene usato dal backend.
- I segreti sono forniti tramite variabili d'ambiente/local configuration e non vengono versionati.

## Alternative considerate

- Gestione manuale degli script senza un migration tool.
- `hibernate.hbm2ddl.auto=update` come meccanismo primario per modificare lo schema.
- Utilizzare un unico ruolo amministrativo per migrazioni e runtime.

## Conseguenze

**Positive**
- Cronologia e checksum delle migrazioni registrati da Flyway.
- Evoluzione riproducibile dello schema attraverso gli ambienti.
- Separazione tra modifica DDL e accesso DML dell'applicazione.
- Rilevamento dei mismatch tra mapping JPA e schema durante l'avvio.

**Trade-off / attenzioni**
- Le migrazioni applicate non devono essere modificate; le correzioni richiedono nuove migrazioni.
- Le migrazioni devono essere revisionate, testate e incluse nel controllo versione.
- I privilegi effettivi dei ruoli devono essere verificati, soprattutto su oggetti preesistenti e in produzione.
- La strategia di rollback/forward-fix e la pipeline di rilascio devono essere definite prima del deployment.
- Non sono ancora state aggiunte migrazioni di dominio; l'integrazione è configurata ma la baseline fisica resta da completare.
