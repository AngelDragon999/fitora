# ADR-003 — API REST e contesto palestra nell'URL

| Campo | Valore |
|---|---|
| Stato | Accepted |
| Data | 30 novembre 2026 |
| Ambito | Comunicazione frontend/backend |
| Riferimenti | Fitora PRD v0.5; ARCHITECTURE.md, sezione 6 |

## Contesto

La Member Mini App e il canale amministrativo previsto devono comunicare con un backend condiviso. Un utente può appartenere a più palestre e il sistema deve rendere esplicito il contesto operativo delle risorse gestionali.

## Decisione

Adottare API HTTP REST-oriented, trasporto HTTPS negli ambienti distribuiti, payload JSON e versionamento iniziale `/api/v1`.

Per le risorse appartenenti a una palestra, indicare il contesto nel percorso URL, ad esempio:

```text
GET /api/v1/gyms/{gymId}/lessons
POST /api/v1/gyms/{gymId}/lessons/{lessonId}/bookings
```

Il `gymId` nell'URL è un selettore del contesto richiesto. Il backend deve verificare l'identità autenticata, la relativa `GymMembership`, il ruolo e l'appartenenza della risorsa alla palestra indicata.

## Alternative considerate

- `X-Gym-Id` in un header HTTP dedicato.
- Contesto palestra implicito ricavato solo dalla sessione o dal token.

## Conseguenze

**Positive**
- Il contesto della risorsa è visibile e comprensibile nell'API.
- La gerarchia tra palestra e risorse è esplicita.
- Facilita la diagnosi e la documentazione degli endpoint.

**Trade-off / attenzioni**
- Il valore nell'URL può essere manipolato dal client e deve quindi essere sempre autorizzato lato server.
- Le API globali del Super Admin avranno un perimetro distinto, da definire nel disegno dettagliato delle API.
