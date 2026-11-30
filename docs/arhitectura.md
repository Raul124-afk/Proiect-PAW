# Arhitectură

Proiectul este o aplicație Spring Boot cu interfață Thymeleaf. Sursele backend și frontend sunt în directoare distincte, iar Maven le include într-un singur JAR. La rulare există un singur server HTTP; frontendul nu necesită Node.js sau un proces separat.

```mermaid
flowchart LR
    Browser[Safari / alt browser] -->|Pagini HTML, sesiune| Security[Spring Security]
    Browser -->|Fetch JSON + CSRF| Security
    Client[Client API] -->|Bearer JWT| Security
    Security --> Controllers[Controller REST / pagini]
    Controllers --> Access[AccessService: rol și pacient]
    Controllers --> Services[Servicii: portal, medicație, măsurători]
    Services --> Repositories[Spring Data JPA / Hibernate]
    Repositories --> DB[(PostgreSQL / H2 demo)]
    Flyway[Migrări SQL Flyway] --> DB
    Scheduler[Simulator programat] --> Services
    Services --> Live[VitalsBroadcaster]
    Live -->|WebSocket filtrat pe pacient| Browser
```

## Backend

`backend/src/main/java/ro/ubm/monitorizare_medicala/`:

- `controller`: primește HTTP, validează intrările și livrează JSON sau pagini. Entitățile medicației sunt transformate în DTO-uri înainte de răspuns.
- `service`: tranzacții, reguli de acces, pacienți, tratamente, alerte, programări și simulare. Dependențele sunt injectate prin constructor.
- `repository`: acces la date prin Spring Data. Măsurătorile și medicația folosesc filtrare și paginare în baza de date.
- `model`: opt entități persistente. Medicația are relații JPA `ManyToOne` și o versiune pentru editări simultane.
- `config` și `security`: lanțurile de securitate, codarea parolelor, JWT, bootstrap și WebSocket.

Schema este gestionată exclusiv de Flyway, din `backend/src/main/resources/db/migration`. Hibernate folosește `ddl-auto=validate`; nu creează și nu modifică tabelele. `open-in-view=false` închide sesiunea Hibernate înainte de randarea paginii, deci datele necesare sunt încărcate în servicii. Lista de medicație încarcă pacientul și autorii prin `@EntityGraph`.

## Frontend

`frontend/templates/` conține autentificarea, înregistrarea, portalul și pagina de eroare. `frontend/static/portal.js` gestionează navigarea, formularele, cererile Fetch, graficele SVG și actualizările WebSocket. CSS folosește Grid, Flexbox și reguli responsive.

Pagini: Dashboard, Pacienți, Fișa pacientului, Măsurători, Medicație, Alerte, Programări, Simulator, Administrare și Contul meu. Vizibilitatea meniului depinde de rol; fiecare operație este verificată și pe server.

## Fluxuri principale

1. Medicul adaugă o măsurătoare. Serverul verifică pacientul, salvează datele și generează alerte pentru pragurile depășite. WebSocket anunță numai personalul cu acces la fișa respectivă; browserul reîncarcă datele și graficele.
2. Medicul înregistrează un tratament cu doză, frecvență și perioadă. Pacientul îl poate consulta în fișă și în Medicația mea. Suspendarea și încheierea păstrează înregistrarea. O editare trimite `version`; o versiune veche primește HTTP 409.
3. Programarea este validată față de intervalele medicului. Blocarea tranzacțională împiedică salvarea simultană a două intervale suprapuse.
4. Simulatorul produce exclusiv date fictive pentru fișe demonstrative. Valorile trec prin aceleași servicii, salvare și alerte ca măsurătorile manuale. Se oprește după maximum cinci minute sau 100 de valori.

## Limitele implementării

Fluxul live este demonstrat cu simulatorul și introducerea manuală; aplicația nu include conectare la senzori medicali reali. Medicația este o evidență introdusă de personal; aplicația nu calculează doze și nu recomandă tratamente. Stările tratamentelor sunt schimbate explicit de personal. Perioadele viitoare sau depășite sunt etichetate în interfață.

Istoricul păstrează înregistrările încheiate și creatorul/ultimul editor. Nu există un jurnal complet al fiecărei versiuni anterioare a câmpurilor unui tratament. WebSocket și simulatorul folosesc memoria procesului; rularea distribuită cu mai multe instanțe ar necesita un broker comun și coordonarea simulărilor.
