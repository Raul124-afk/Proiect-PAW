package ro.ubm.monitorizare_medicala.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import ro.ubm.monitorizare_medicala.service.MedicationService;

import java.util.Map;

@RestController
@RequestMapping("/web-api/portal")
public class MedicationController {
    private final MedicationService medications;

    public MedicationController(MedicationService medications) {
        this.medications = medications;
    }

    @GetMapping("/medications")
    public Map<String, Object> list(
            @RequestParam(required = false) Long patientId,
            @RequestParam(defaultValue = "") String status,
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return medications.list(patientId, status, q, page, size);
    }

    @GetMapping("/medications/{id}")
    public Map<String, Object> detail(@PathVariable Long id) {
        return medications.detail(id);
    }

    @PostMapping("/patients/{patientId}/medications")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> create(
            @PathVariable Long patientId, @Valid @RequestBody MedicationInput in) {
        return medications.create(patientId, in);
    }

    @PutMapping("/medications/{id}")
    public Map<String, Object> update(
            @PathVariable Long id, @Valid @RequestBody MedicationInput in) {
        return medications.update(id, in);
    }
}
