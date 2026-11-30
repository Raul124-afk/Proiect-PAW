# Pornire, testare și migrări

## IntelliJ și frontend

Deschide folderul rădăcină sau `pom.xml`, selectează JDK 21 și execută **Reload All Maven Projects**. Directoarele `backend/` și `frontend/` sunt separate în Project. Frontendul folosește HTML5, CSS3, JavaScript, Thymeleaf, Fetch, WebSocket și SVG; nu necesită React sau Node.js. Maven include șabloanele și fișierele statice în JAR.

## Demo, fără PostgreSQL

Din rădăcină:

```bash
./mvnw -pl backend spring-boot:run -Dspring-boot.run.profiles=demo -Dspring-boot.run.arguments=--server.port=18080
```

Deschide `http://localhost:18080` în Safari. În IntelliJ se poate folosi configurația **Monitorizare medicala - DEMO**; pe macOS există și `porneste-demo.command`. Profilul creează date fictive și folosește fișierul H2 `data/medical-demo.mv.db`, relativ la directorul de lucru. Configurația IntelliJ are directorul de lucru `backend`.

| Rol | Utilizator demo | Parolă demo |
| --- | --- | --- |
| Administrator | `admin_demo` | `DemoAdmin2026!` |
| Medic | `medic` | `DemoMedical2026!` |
| Al doilea medic | `medic2_demo` | `DemoMedical2026!` |
| Pacient | `pacient_demo` | `DemoPacient2026!` |

Conturile existente nu își schimbă parolele la pornire. Medicația demonstrativă este etichetată fictiv și nu reprezintă o recomandare de tratament.

## PostgreSQL pe o bază goală

Necesită JDK 21 și Docker cu PostgreSQL sau o instanță PostgreSQL locală. Configurează în terminal ori în mediul configurației IntelliJ:

- `DB_PASSWORD`: parola aleasă pentru baza locală;
- `DB_URL`: implicit `jdbc:postgresql://localhost:5432/medical_db`;
- `DB_USERNAME`: implicit `postgres`;
- `APP_PASSWORD`: parola inițială pentru contul `medic`, dacă baza nu are conturi;
- `APP_ADMIN_PASSWORD`: parola inițială pentru `admin`, dacă dorești bootstrap de administrator;
- `JWT_SECRET`: minimum 32 de octeți pentru o cheie persistentă; altfel cheia este temporară.

Parolele inițiale au minimum 12 caractere și maximum 72 de octeți UTF-8. Nu se adaugă parole reale în Git. Fișierele `.env` nu sunt încărcate automat de Maven sau Java.

```bash
docker compose up -d db
./mvnw -pl backend spring-boot:run
```

Nu este nevoie să creezi tabele manual. Flyway aplică V1, V2 și V3, iar Hibernate validează schema. Deschide `http://localhost:8080`. Docker păstrează datele în volum. Dacă există deja PostgreSQL pe portul 5432, folosește instanța existentă sau configurează un alt port în Docker și `DB_URL`.

## Actualizarea bazei existente fără Flyway

Această procedură este pentru versiunea anterioară a portalului, cu tabelele `users`, `patients`, `vital_signs`, `medical_notes`, `alert_rules`, `medical_alerts`, `appointments`. Nu activa baseline pentru o bază necunoscută sau pentru versiuni mai vechi cu altă schemă.

1. Oprește toate instanțele aplicației conectate la acea bază.
2. Fă backup. Pentru PostgreSQL: `pg_dump --format=custom --dbname=medical_db --file=medical_db-inainte-de-flyway.dump`, cu autentificarea locală configurată. Pentru H2, copiază fișierul `.mv.db` după oprirea aplicației. Păstrează backupul în afara repository-ului.
3. Rulează verificările din [scripts/verifica-baza.sql](../scripts/verifica-baza.sql). Referințele invalide trebuie clarificate înainte de migrare; nu se șterg automat înregistrări.
4. La prima pornire setează **doar pentru procesul respectiv** `DB_BASELINE_EXISTING=true`. De exemplu, pentru PostgreSQL:

```bash
DB_BASELINE_EXISTING=true ./mvnw -pl backend spring-boot:run
```

Pentru demo existent:

```bash
DB_BASELINE_EXISTING=true ./mvnw -pl backend spring-boot:run -Dspring-boot.run.profiles=demo -Dspring-boot.run.arguments=--server.port=18080
```

5. Flyway marchează schema existentă la V1 și aplică V2–V3. Verifică `SELECT version, description, type, success FROM flyway_schema_history ORDER BY installed_rank;` și compară numărul pacienților/măsurătorilor cu cel dinainte.
6. Repornește fără `DB_BASELINE_EXISTING`. Din acest moment baseline nu mai este necesar. Nu salva opțiunea în configurațiile comune IntelliJ.

Implicit, baseline este oprit, `clean` este interzis și Hibernate are `ddl-auto=validate`. Dacă o cheie străină nu se poate aplica sau schema nu corespunde, pornirea eșuează cu o eroare explicită; aplicația nu elimină date pentru a continua. Pentru PostgreSQL, fiecare fișier de migrare rulează tranzacțional. H2 are limitări de tranzacționare pentru DDL; backupul rămâne necesar.

## Testare și pachet

```bash
./mvnw test
./mvnw package
java -jar backend/target/monitorizare-medicala-0.0.1-SNAPSHOT.jar --spring.profiles.active=demo --server.port=18080
```

Cele 30 de teste acoperă API-urile reale, sesiuni/JWT/CSRF, roluri, WebSocket, medicație, conflicte, arhivare, CSV și migrări. Testele Spring folosesc baze H2 în memorie create prin Flyway și validate de Hibernate, fără `create-drop`. `DatabaseMigrationTests` verifică o bază goală, upgrade cu păstrarea datelor, refuzul baseline implicit și integritatea referențială.

La schimbări viitoare de schemă se adaugă o migrare nouă. Nu modifica migrările deja aplicate și nu folosi `clean`, `drop`, `ddl-auto=create` sau ștergerea fișierului H2 pentru a rezolva o eroare pe baza cu date păstrate.
