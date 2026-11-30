-- O asociere invalidă blochează migrarea; nu ștergem și nu corectăm automat datele.
ALTER TABLE patients ADD CONSTRAINT fk_patients_doctor FOREIGN KEY (doctor_id) REFERENCES users (id);
ALTER TABLE patients ADD CONSTRAINT fk_patients_user FOREIGN KEY (user_id) REFERENCES users (id);
ALTER TABLE vital_signs ADD CONSTRAINT fk_vitals_patient FOREIGN KEY (patient_id) REFERENCES patients (id);
ALTER TABLE medical_notes ADD CONSTRAINT fk_notes_patient FOREIGN KEY (patient_id) REFERENCES patients (id);
ALTER TABLE medical_notes ADD CONSTRAINT fk_notes_author FOREIGN KEY (author_id) REFERENCES users (id);
ALTER TABLE alert_rules ADD CONSTRAINT fk_rules_patient FOREIGN KEY (patient_id) REFERENCES patients (id);
ALTER TABLE medical_alerts ADD CONSTRAINT fk_alerts_patient FOREIGN KEY (patient_id) REFERENCES patients (id);
ALTER TABLE medical_alerts ADD CONSTRAINT fk_alerts_measurement FOREIGN KEY (measurement_id) REFERENCES vital_signs (id);
ALTER TABLE medical_alerts ADD CONSTRAINT fk_alerts_reviewer FOREIGN KEY (reviewed_by) REFERENCES users (id);
ALTER TABLE appointments ADD CONSTRAINT fk_appointments_patient FOREIGN KEY (patient_id) REFERENCES patients (id);
ALTER TABLE appointments ADD CONSTRAINT fk_appointments_doctor FOREIGN KEY (doctor_id) REFERENCES users (id);
CREATE INDEX idx_patients_doctor ON patients (doctor_id);
CREATE INDEX idx_appointments_doctor_time ON appointments (doctor_id, scheduled_at);
CREATE INDEX idx_notes_patient_created ON medical_notes (patient_id, created_at);
