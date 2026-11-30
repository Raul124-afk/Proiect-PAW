-- Verificări exclusiv de citire pentru versiunea anterioară, înainte de baseline.
-- Fiecare valoare din a doua interogare trebuie să fie 0.
SELECT 'users' AS tabel, COUNT(*) AS inregistrari FROM users
UNION ALL SELECT 'patients', COUNT(*) FROM patients
UNION ALL SELECT 'vital_signs', COUNT(*) FROM vital_signs
UNION ALL SELECT 'medical_notes', COUNT(*) FROM medical_notes
UNION ALL SELECT 'medical_alerts', COUNT(*) FROM medical_alerts
UNION ALL SELECT 'alert_rules', COUNT(*) FROM alert_rules
UNION ALL SELECT 'appointments', COUNT(*) FROM appointments;

SELECT 'patients.doctor_id' AS referinta, COUNT(*) AS referinte_invalide FROM patients p LEFT JOIN users u ON p.doctor_id=u.id WHERE p.doctor_id IS NOT NULL AND u.id IS NULL
UNION ALL SELECT 'patients.user_id', COUNT(*) FROM patients p LEFT JOIN users u ON p.user_id=u.id WHERE p.user_id IS NOT NULL AND u.id IS NULL
UNION ALL SELECT 'vital_signs.patient_id', COUNT(*) FROM vital_signs v LEFT JOIN patients p ON v.patient_id=p.id WHERE v.patient_id IS NULL OR p.id IS NULL
UNION ALL SELECT 'medical_notes.patient_id', COUNT(*) FROM medical_notes n LEFT JOIN patients p ON n.patient_id=p.id WHERE p.id IS NULL
UNION ALL SELECT 'medical_notes.author_id', COUNT(*) FROM medical_notes n LEFT JOIN users u ON n.author_id=u.id WHERE u.id IS NULL
UNION ALL SELECT 'alert_rules.patient_id', COUNT(*) FROM alert_rules r LEFT JOIN patients p ON r.patient_id=p.id WHERE p.id IS NULL
UNION ALL SELECT 'medical_alerts.patient_id', COUNT(*) FROM medical_alerts a LEFT JOIN patients p ON a.patient_id=p.id WHERE p.id IS NULL
UNION ALL SELECT 'medical_alerts.measurement_id', COUNT(*) FROM medical_alerts a LEFT JOIN vital_signs v ON a.measurement_id=v.id WHERE v.id IS NULL
UNION ALL SELECT 'medical_alerts.reviewed_by', COUNT(*) FROM medical_alerts a LEFT JOIN users u ON a.reviewed_by=u.id WHERE a.reviewed_by IS NOT NULL AND u.id IS NULL
UNION ALL SELECT 'appointments.patient_id', COUNT(*) FROM appointments a LEFT JOIN patients p ON a.patient_id=p.id WHERE p.id IS NULL
UNION ALL SELECT 'appointments.doctor_id', COUNT(*) FROM appointments a LEFT JOIN users u ON a.doctor_id=u.id WHERE u.id IS NULL;
