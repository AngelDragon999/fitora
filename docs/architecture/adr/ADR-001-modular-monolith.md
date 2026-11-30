# ADR-001 — Modular Monolith e Package by Feature

| Campo | Valore |
|---|---|
| Stato | Accepted |
| Data | 30 novembre 2026 |
| Ambito | Backend |
| Riferimenti | Fitora PRD v0.5; ARCHITECTURE.md, sezioni 3 e 5 |

## Contesto

Fitora deve offrire più funzionalità collegate (identità, palestre, iscritti, corsi, lezioni, prenotazioni, presenze, abbonamenti e audit). Nell'MVP il team deve poter sviluppare e rilasciare il backend senza introdurre complessità operativa non necessaria, mantenendo responsabilità e dipendenze comprensibili.

## Decisione

Adottare un **Modular Monolith**: una sola applicazione Spring Boot distribuibile, organizzata per moduli funzionali (**Package by Feature**).

I moduli iniziali sono `identity`, `gym`, `member`, `course`, `booking`, `attendance`, `subscription`, `audit` e `shared`.

Ogni modulo possiede la propria logica e il proprio accesso ai dati. Gli altri moduli interagiscono tramite servizi, interfacce o contratti applicativi esposti dal modulo proprietario; non accedono direttamente ai suoi repository.

La suddivisione interna può usare controller, DTO, service, repository ed entity quando appropriato. `shared` è riservato a componenti tecnici realmente trasversali e non deve contenere logica di dominio generica.

## Alternative considerate

- **Monolite senza moduli espliciti:** inizialmente semplice, ma favorisce l'accoppiamento e la crescita di package globali.
- **Microservizi:** offrono deploy e scaling indipendenti, ma introducono comunicazione remota, osservabilità e gestione distribuita non giustificate dai bisogni MVP attuali.

## Conseguenze

**Positive**
- Un solo deployment backend e un modello operativo iniziale più semplice.
- Confini funzionali leggibili e responsabilità più chiare.
- Possibilità di testare i casi d'uso senza introdurre comunicazione di rete tra moduli.

**Trade-off / attenzioni**
- I moduli condividono processo e database; i confini devono essere rispettati nel codice.
- La separazione futura in servizi indipendenti non sarà automatica: richiederà revisione dei contratti e della persistenza.
- I confini dei moduli potranno essere raffinati durante i vertical slice.

## Note di implementazione

La struttura attuale `controller/`, `dto/` e `service/` è un bootstrap/prototipo formativo, non la struttura definitiva. Non è necessario cancellarla prima della progettazione: verrà rifattorizzata o sostituita quando verranno implementati i primi moduli di dominio.
