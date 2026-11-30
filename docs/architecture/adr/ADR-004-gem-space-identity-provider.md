# ADR-004 — Gem Space come Identity Provider dell'MVP

| Campo | Valore |
|---|---|
| Stato | Accepted — dettagli di integrazione TBD |
| Data | 30 novembre 2026 |
| Ambito | Autenticazione |
| Riferimenti | Fitora PRD v0.5, D-020; ARCHITECTURE.md, sezioni 8 e 9 |

## Contesto

La prima esperienza applicativa prevista è una Gem Space Mini App. Il prodotto ha deciso di utilizzare Gem Space come unico Identity Provider per l'autenticazione nell'MVP. Fitora deve comunque gestire autonomamente identità applicative, ruoli, autorizzazioni e associazioni alle palestre.

## Decisione

Gem Space è l'unico Identity Provider previsto per l'MVP. Nel contesto Mini App, il frontend utilizza il Bridge SDK per ottenere il token previsto dalla piattaforma e lo invia al backend. Il backend verifica il token prima di considerare attendibili le relative informazioni.

Fitora gestisce internamente RBAC e `GymMembership`. Non si presume che il token Gem Space contenga i ruoli applicativi o il tenant Fitora.

## Alternative considerate

- Introdurre un sistema locale Fitora con username/password.
- Utilizzare più Identity Provider nell'MVP.

Queste alternative non sono adottate nella baseline corrente.

## Conseguenze

**Positive**
- Coerenza con la decisione di prodotto di utilizzare Gem Space come provider unico.
- Minore responsabilità di Fitora nella gestione diretta delle credenziali utente.

**Trade-off / questioni aperte**
- La verifica JWT dipende dalle specifiche ufficiali (chiavi, algoritmo, issuer, audience, claim e rotazione), ancora da validare.
- Il collegamento sicuro tra il profilo Fitora creato dal Gym Admin e l'identità Gem Space resta aperto (PRD Q-008).
- Il flusso di autenticazione del portale amministrativo esterno deve essere verificato; non si assume che il Bridge SDK sia disponibile fuori dalla Mini App.
- La disponibilità o indisponibilità del provider influenza l'accesso alla piattaforma.

## Conseguenza operativa

Non implementare la verifica JWT con valori ipotizzati. Prima dell'integrazione end-to-end acquisire e verificare la documentazione ufficiale Gem Space.
