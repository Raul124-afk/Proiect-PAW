# Modelul bazei de date

Opt entități persistente. PostgreSQL este baza principală; H2 este folosit în demo și teste. Diagrama descrie cheile străine efective create prin Flyway.

```mermaid
erDiagram
    USERS o|--o{ PATIENTS : "doctor_id"
    USERS o|--o| PATIENTS : "user_id unic"
    PATIENTS ||--o{ VITAL_SIGNS : "patient_id"
    PATIENTS ||--o{ MEDICAL_NOTES : "patient_id"
    USERS ||--o{ MEDICAL_NOTES : "author_id"
    PATIENTS ||--o| ALERT_RULES : "patient_id unic"
    PATIENTS ||--o{ MEDICAL_ALERTS : "patient_id"
    VITAL_SIGNS ||--o{ MEDICAL_ALERTS : "measurement_id"
    USERS o|--o{ MEDICAL_ALERTS : "reviewed_by"
    PATIENTS ||--o{ APPOINTMENTS : "patient_id"
    USERS ||--o{ APPOINTMENTS : "doctor_id"
    PATIENTS ||--o{ MEDICATIONS : "patient_id"
    USERS ||--o{ MEDICATIONS : "prescribed_by"
    USERS ||--o{ MEDICATIONS : "updated_by"
    USERS {
        bigint id PK
        varchar username UK
        varchar password
        varchar full_name
        varchar role
        boolean enabled
    }
    PATIENTS {
        bigint id PK
        varchar full_name
        date birth_date
        varchar sex
        varchar email
        varchar phone
        bigint doctor_id FK
        bigint user_id FK,UK
        boolean archived
        boolean demo
        timestamp created_at
    }
    VITAL_SIGNS {
        bigint id PK
        bigint patient_id FK
        int heart_rate
        int oxygen_level
        varchar blood_pressure
        double temperature
        timestamp timestamp
    }
    MEDICAL_NOTES {
        bigint id PK
        bigint patient_id FK
        bigint author_id FK
        varchar body
        timestamp created_at
    }
    ALERT_RULES {
        bigint id PK
        bigint patient_id FK,UK
        int heart_rate_min
        int heart_rate_max
        int oxygen_min
        double temperature_min
        double temperature_max
        int systolic_min
        int systolic_max
        int diastolic_min
        int diastolic_max
    }
    MEDICAL_ALERTS {
        bigint id PK
        bigint patient_id FK
        bigint measurement_id FK
        varchar metric
        varchar message
        varchar status
        bigint reviewed_by FK
        timestamp created_at
        timestamp updated_at
    }
    APPOINTMENTS {
        bigint id PK
        bigint patient_id FK
        bigint doctor_id FK
        timestamp scheduled_at
        int duration_minutes
        varchar reason
        varchar status
    }
    MEDICATIONS {
        bigint id PK
        bigint patient_id FK
        bigint prescribed_by FK
        bigint updated_by FK
        varchar medicine_name
        varchar dose
        varchar frequency
        varchar instructions
        date start_date
        date end_date
        varchar status
        timestamp created_at
        timestamp updated_at
        bigint version
    }
```

`patients.doctor_id` și `patients.user_id` pot fi nule pentru fișele nerepartizate sau fără cont web. Câmpul `vital_signs.patient_id` rămâne nullable pentru compatibilitatea schemei anterioare; API-ul cere un pacient valid. Un utilizator poate avea cel mult o fișă asociată ca pacient. O fișă poate avea cel mult un set de praguri individuale.

`Medication` mapează pacientul, creatorul și ultimul editor prin `@ManyToOne(fetch=LAZY)`. Relațiile entităților inițiale sunt păstrate ca ID-uri în Java și sunt protejate de chei străine în baza de date. Rolurile medic/pacient ale conturilor referite sunt verificate în serviciile aplicației.

## Migrări

| Versiune | Rol |
| --- | --- |
| `V1__schema_initiala.sql` | Cele șapte tabele ale versiunii inițiale și indexul măsurătorilor |
| `V2__medicatia_pacientilor.sql` | Medicație, relații JPA, perioade, stări și versiune |
| `V3__integritate_referentiala.sql` | Cheile străine ale tabelelor existente și indexuri suplimentare |

O bază goală execută V1–V3. Versiunea existentă, verificată și salvată prin backup, este marcată explicit la V1 și primește V2–V3. Activarea baseline nu este implicită. Vezi [procedura de actualizare](pornire-si-migrari.md).

Migrările aplicate nu se modifică: Flyway le verifică suma de control. Orice schimbare viitoare primește un fișier nou `V4__...sql`. Aplicația blochează `clean` și validează schema Hibernate la pornire.

## Integritate și indexuri

- Cheile străine resping referințele către pacienți și conturi inexistente. Nu există ștergere în cascadă.
- Medicația acceptă numai `ACTIVA`, `SUSPENDATA`, `INCHEIATA`; baza verifică `end_date >= start_date` când există o dată finală.
- `username`, asocierea fișă–cont și asocierea praguri–fișă sunt unice.
- Indexuri pentru măsurători pe pacient și timp, pacienți pe medic, programări pe medic și timp, observații pe pacient și dată, medicație pe pacient/perioadă și stare.
- `@Version` verifică editările simultane ale medicației. Programările folosesc blocare pe medic pentru verificarea suprapunerilor.

Datele demonstrative sunt create doar în profilul `demo`, după migrări. Datele utilizatorilor și parolele nu sunt introduse în fișierele SQL din Git.
