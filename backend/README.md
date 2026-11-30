# BACKEND — serverul Java

Directorul **backend** este separat de frontend în arborele IntelliJ.

- `src/main/java/ro/ubm/monitorizare_medicala/`: codul Java Spring Boot.
- `controller/`: pagini și API REST.
- `service/`: logica aplicației, accesul pe rol/pacient, medicația, alertele și simulatorul.
- `model/`: utilizatori, pacienți, măsurători, medicație, observații, programări, praguri și alerte.
- `repository/`: Spring Data JPA pentru PostgreSQL și H2.
- `security/` și `config/`: autentificare, JWT, CSRF și WebSocket.
- `src/main/resources/`: configurațiile aplicației și migrările SQL Flyway în `db/migration/`.
- `src/test/java/`: teste de integrare.

Clasa de pornire: `MonitorizareMedicalaApplication`. Din rădăcină: `./mvnw -pl backend spring-boot:run -Dspring-boot.run.profiles=demo`. Instrucțiunile complete sunt în README-ul principal și în [documentație](../docs/README.md).

Schema este creată prin Flyway și validată de Hibernate. Pentru actualizarea bazei existente fără Flyway, urmează [procedura cu backup și baseline explicit](../docs/pornire-si-migrari.md).
