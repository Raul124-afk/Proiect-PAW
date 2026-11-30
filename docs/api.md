# API

API-ul portalului folosește JSON, sesiunea browserului și CSRF la modificări. Prefixul este `/web-api/portal`. Listele returnează numai datele permise contului curent. Identificatorii din URL sunt verificați pe server.

## Rute ale portalului

| Metodă și rută, relativ la prefix | Rol |
| --- | --- |
| `GET /me` | Identitatea curentă, rol, fișa asociată și modul demo |
| `GET /dashboard` | Statistici pentru personal |
| `GET /patients?q=&archived=false` | Fișe vizibile, cu căutare |
| `GET /patients/{id}` | Fișă, observații, praguri și ultimele măsurători |
| `POST /patients` | Creare fișă, personal |
| `PUT /patients/{id}` | Editare fișă, personal |
| `PUT /patients/{id}/archive?archived=true` | Arhivare/reactivare, personal |
| `POST /patients/{id}/notes` | Observație medicală, personal |
| `PUT /patients/{id}/rules` | Praguri individuale, personal |
| `GET /measurements?patientId=&from=&to=&page=0&size=20` | Măsurători paginate |
| `GET /measurements.csv?patientId=&from=&to=` | Export filtrat, maximum 10.000 de rânduri |
| `GET /medications?patientId=&status=&q=&page=0&size=20` | Medicație paginată și filtrată |
| `GET /medications/{id}` | Detaliile unui tratament |
| `POST /patients/{id}/medications` | Înregistrare tratament, personal |
| `PUT /medications/{id}` | Editare și schimbarea stării, personal |
| `GET /alerts?patientId=&status=` | Alerte vizibile |
| `PUT /alerts/{id}/status` | Flux `NOUA → VERIFICATA → INCHISA`, personal |
| `GET /appointments?from=&to=` | Programări vizibile |
| `POST /appointments` | Creare / solicitare programare |
| `PUT /appointments/{id}` | Editare; pacientul poate doar anula propria programare |
| `GET /doctors` | Opțiuni de personal |
| `GET /users` | Utilizatori, administrator |
| `POST /users` | Creare cont, administrator |
| `PUT /users/{id}` | Rol, nume și stare, administrator |
| `GET /simulation` | Sesiuni de simulare vizibile, personal |
| `POST /simulation/start` | Pornire pentru o fișă demo |
| `POST /simulation/{patientId}/stop` | Oprire de către inițiator sau administrator |

În afara prefixului: `POST /web-api/vitals` înregistrează măsurători, `GET /web-api/csrf` furnizează tokenul și numele antetului, `POST /login` autentifică formularul, `POST /logout` închide sesiunea. Înregistrarea publică este `POST /inregistrare` și creează numai pacienți.

## Medicație

Creare: `POST /web-api/portal/patients/12/medications` cu antetul CSRF și sesiune de medic repartizat pacientului sau administrator.

```json
{
  "medicineName": "Medicament DEMO (fictiv)",
  "dose": "Doză demonstrativă",
  "frequency": "Frecvență demonstrativă",
  "instructions": "Exemplu de evidență pentru prezentarea aplicației.",
  "startDate": "2026-11-30",
  "endDate": "2026-12-07",
  "status": "ACTIVA"
}
```

Crearea răspunde cu 201. DTO-ul include câmpurile de mai sus, `id`, `patientId`, `patientName`, `patientArchived`, `prescribedBy`, `updatedBy`, `createdAt`, `updatedAt`, `version` și `period`. Nu include entități `User`, hash-uri sau alte fișe.

Editare: `PUT /web-api/portal/medications/5`, cu aceleași câmpuri și `"version": 0` (valoarea primită la citire). Pacientul nu poate fi schimbat prin editarea tratamentului. Versiunea se incrementează la salvare; o versiune depășită produce 409. Stări acceptate: `ACTIVA`, `SUSPENDATA`, `INCHEIATA`. Data finală poate fi nulă și nu poate preceda data de început.

`period` este calculat din date: `PLANIFICATA`, `IN_DESFASURARE` sau `PERIOADA_INCHEIATA`. Acesta nu schimbă automat starea persistentă. Filtrul `status` folosește starea introdusă de personal. `q` caută literal în numele medicamentului sau pacientului, cu maximum 120 de caractere. `size` este între 1 și 100; paginile încep de la zero.

```json
{
  "items": [],
  "total": 0,
  "page": 0,
  "size": 20
}
```

Tratamentele încheiate sau suspendate și cele ale unei fișe arhivate rămân consultabile. Fișele arhivate refuză crearea/editarea tratamentelor. Nu există ștergere fizică de medicație.

## API JWT

| Rută | Comportament |
| --- | --- |
| `POST /api/auth/login` | JSON cu `username` și `password`; întoarce `accessToken`, `tokenType`, `expiresIn` |
| `GET /api/auth/eu` | Identitatea și rolurile din JWT |
| `GET /api/vitals` | Măsurători permise medicului/administratorului |
| `POST /api/vitals` | Măsurătoare pentru un pacient permis; antet Bearer |

Exemplu de măsurătoare: `{"patientId":12,"heartRate":75,"oxygenLevel":98,"bloodPressure":"120/80","temperature":36.6}`. API-ul JWT pentru măsurători este păstrat separat de rutele medicației, care folosesc sesiune și CSRF.

## Erori

- 400: câmpuri, date, stare sau paginare invalide.
- 401: autentificare absentă sau token invalid.
- 403: rol/pacient nepermis ori CSRF lipsă.
- 404: înregistrare inexistentă.
- 409: editare concurentă, fișă arhivată la medicație, asociere duplicată sau conflict de programare.

Controllerele portalului răspund cu `{"message":"Explicație în română"}` pentru erorile de domeniu. Erorile filtrului de securitate JWT sunt `ProblemDetail`. Frontendul tratează și răspunsurile fără corp JSON și redirecționează la login la 401.
