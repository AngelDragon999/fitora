# ADR-005 — Canali frontend di Fitora

| Campo | Valore |
|---|---|
| Stato | Accepted direction — canale amministrativo da validare |
| Data | 30 novembre 2026 |
| Ambito | Frontend e accesso utenti |
| Riferimenti | Fitora PRD v0.5; ARCHITECTURE.md, sezioni 3 e 4 |

## Contesto

Fitora serve utenti finali (Member) e operatori della palestra/piattaforma (Gym Admin, Instructor e Super Admin). Le interfacce devono essere adeguate alle rispettive attività, pur condividendo un backend e le regole applicative.

## Decisione

La direzione architetturale prevede due canali:

1. **Member Mini App:** esperienza iniziale per Member nell'ambiente Gem Space.
2. **Admin Web Portal:** canale aggiuntivo da browser esterno per Gym Admin, Instructor e Super Admin.

Entrambi i canali, quando disponibili, utilizzeranno lo stesso backend Spring Boot e le stesse API REST. L'Admin Web Portal resta subordinato alla verifica di un flusso di autenticazione compatibile con Gem Space fuori dalla Mini App.

## Alternative considerate

- Una sola interfaccia per tutti i ruoli.
- Interfacce frontend completamente separate con backend distinti.

## Conseguenze

**Positive**
- Esperienza differenziata per gli iscritti e per gli operatori.
- Regole di business e autorizzazioni centralizzate nel backend.
- Possibilità di mantenere il portale amministrativo come canale aggiuntivo senza duplicare il backend.

**Trade-off / questioni aperte**
- L'autenticazione del portale esterno deve essere verificata con il provider unico deciso per l'MVP.
- La scelta tra un unico codebase React con aree separate e applicazioni frontend distinte sarà definita nel design frontend.
- Il perimetro esatto e la priorità di rilascio del portale amministrativo devono rimanere coerenti con lo Scope MVP e con la validazione cliente.
