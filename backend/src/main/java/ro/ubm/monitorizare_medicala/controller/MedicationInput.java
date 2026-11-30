package ro.ubm.monitorizare_medicala.controller;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record MedicationInput(
        @NotBlank(message = "Completează numele medicamentului.")
                @Size(
                        max = 120,
                        message = "Numele medicamentului poate avea maximum 120 de caractere.")
                String medicineName,
        @NotBlank(message = "Completează doza.")
                @Size(max = 100, message = "Doza poate avea maximum 100 de caractere.")
                String dose,
        @NotBlank(message = "Completează frecvența administrării.")
                @Size(max = 120, message = "Frecvența poate avea maximum 120 de caractere.")
                String frequency,
        @Size(max = 1000, message = "Instrucțiunile pot avea maximum 1000 de caractere.")
                String instructions,
        @NotNull(message = "Alege data începerii tratamentului.") LocalDate startDate,
        LocalDate endDate,
        @NotNull(message = "Alege starea tratamentului.")
                @Pattern(
                        regexp = "ACTIVA|SUSPENDATA|INCHEIATA",
                        message = "Starea tratamentului nu este validă.")
                String status,
        Long version) {}
