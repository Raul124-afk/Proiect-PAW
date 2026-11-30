package ro.ubm.monitorizare_medicala;

import static org.junit.jupiter.api.Assertions.*;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import java.util.UUID;

import javax.sql.DataSource;

class DatabaseMigrationTests {
    private DataSource database() {
        return new DriverManagerDataSource(
                "jdbc:h2:mem:migration_" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
                "sa",
                "");
    }

    private Flyway flyway(DataSource ds, boolean baseline) {
        return Flyway.configure()
                .dataSource(ds)
                .locations("classpath:db/migration")
                .baselineOnMigrate(baseline)
                .baselineVersion("1")
                .cleanDisabled(true)
                .load();
    }

    private DataSource legacy() {
        var ds = database();
        new ResourceDatabasePopulator(new ClassPathResource("db/migration/V1__schema_initiala.sql"))
                .execute(ds);
        var jdbc = new JdbcTemplate(ds);
        jdbc.update(
                "INSERT INTO users(id, username, password, full_name, role) VALUES (11, 'legacy',"
                    + " 'hash-pastrat', 'Medic existent', 'ROLE_MEDIC')");
        jdbc.update(
                "INSERT INTO patients(id, full_name, doctor_id) VALUES (22, 'Pacient existent',"
                    + " 11)");
        jdbc.update(
                "INSERT INTO"
                    + " vital_signs(id,patient_id,heart_rate,oxygen_level,blood_pressure,temperature,timestamp)"
                    + " VALUES (33,22,77,98,'120/80',36.6,CURRENT_TIMESTAMP)");
        return ds;
    }

    @Test
    void emptyDatabaseGetsAllMigrationsAndValidHistory() {
        var ds = database();
        assertEquals(3, flyway(ds, false).migrate().migrationsExecuted);
        flyway(ds, false).validate();
        var jdbc = new JdbcTemplate(ds);
        assertEquals(0L, jdbc.queryForObject("SELECT COUNT(*) FROM medications", Long.class));
        assertEquals(
                3L,
                jdbc.queryForObject(
                        "SELECT COUNT(*) FROM \"flyway_schema_history\" WHERE \"success\"=TRUE AND"
                            + " \"type\"='SQL'",
                        Long.class));
        assertEquals(0, flyway(ds, false).migrate().migrationsExecuted);
    }

    @Test
    void explicitLegacyBaselinePreservesAccountsPatientsAndMeasurements() {
        var ds = legacy();
        assertEquals(2, flyway(ds, true).migrate().migrationsExecuted);
        var jdbc = new JdbcTemplate(ds);
        assertEquals(
                "hash-pastrat",
                jdbc.queryForObject("SELECT password FROM users WHERE id=11", String.class));
        assertEquals(
                "Pacient existent",
                jdbc.queryForObject("SELECT full_name FROM patients WHERE id=22", String.class));
        assertEquals(
                77,
                jdbc.queryForObject(
                        "SELECT heart_rate FROM vital_signs WHERE id=33 AND patient_id=22",
                        Integer.class));
        assertEquals(0L, jdbc.queryForObject("SELECT COUNT(*) FROM medications", Long.class));
        assertEquals(0, flyway(ds, false).migrate().migrationsExecuted);
    }

    @Test
    void nonEmptyDatabaseRequiresExplicitBaselinePermission() {
        var ds = legacy();
        assertThrows(FlywayException.class, () -> flyway(ds, false).migrate());
        assertEquals(
                1L,
                new JdbcTemplate(ds)
                        .queryForObject("SELECT COUNT(*) FROM vital_signs", Long.class));
    }

    @Test
    void migratedDatabaseRejectsBrokenRelationshipsAndInvalidMedicationPeriods() {
        var ds = legacy();
        flyway(ds, true).migrate();
        var jdbc = new JdbcTemplate(ds);
        assertThrows(
                org.springframework.dao.DataIntegrityViolationException.class,
                () ->
                        jdbc.update(
                                "INSERT INTO patients(full_name,doctor_id) VALUES ('Orfan',"
                                    + " 99999)"));
        assertThrows(
                org.springframework.dao.DataIntegrityViolationException.class,
                () ->
                        jdbc.update(
                                "INSERT INTO"
                                    + " medications(patient_id,prescribed_by,updated_by,medicine_name,dose,frequency,start_date,end_date,created_at,updated_at)"
                                    + " VALUES (22,11,11,'Test','Test','Test',DATE"
                                    + " '2026-11-30',DATE"
                                    + " '2026-11-29',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)"));
        assertEquals(1L, jdbc.queryForObject("SELECT COUNT(*) FROM patients", Long.class));
    }
}
