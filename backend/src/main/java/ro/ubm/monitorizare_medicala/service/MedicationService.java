package ro.ubm.monitorizare_medicala.service;

import static ro.ubm.monitorizare_medicala.service.PortalService.map;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import ro.ubm.monitorizare_medicala.controller.MedicationInput;
import ro.ubm.monitorizare_medicala.model.*;
import ro.ubm.monitorizare_medicala.repository.MedicationRepository;

import java.time.*;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class MedicationService {
    private final AccessService access;
    private final MedicationRepository medications;
    private static final Set<String> STATUSES = Set.of("ACTIVA", "SUSPENDATA", "INCHEIATA");

    public MedicationService(AccessService access, MedicationRepository medications) {
        this.access = access;
        this.medications = medications;
    }

    public Map<String, Object> list(Long patientId, String status, String q, int page, int size) {
        if (page < 0 || size < 1 || size > 100)
            throw new IllegalArgumentException(
                    "Pagina trebuie să fie pozitivă, iar dimensiunea între 1 și 100.");
        if (status != null && !status.isBlank() && !STATUSES.contains(status))
            throw new IllegalArgumentException("Starea tratamentului nu este validă.");
        String query = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        if (query.length() > 120)
            throw new IllegalArgumentException("Caută folosind maximum 120 de caractere.");
        List<Long> ids;
        if (patientId != null) {
            access.patient(patientId);
            ids = List.of(patientId);
        } else ids = access.visibleIds();
        Specification<Medication> spec = (root, cq, cb) -> root.get("patient").get("id").in(ids);
        if (status != null && !status.isBlank())
            spec = spec.and((root, cq, cb) -> cb.equal(root.get("status"), status));
        if (!query.isEmpty()) {
            String pattern =
                    "%" + query.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
            spec =
                    spec.and(
                            (root, cq, cb) ->
                                    cb.or(
                                            cb.like(
                                                    cb.lower(root.get("medicineName")),
                                                    pattern,
                                                    '\\'),
                                            cb.like(
                                                    cb.lower(root.get("patient").get("fullName")),
                                                    pattern,
                                                    '\\')));
        }
        var result =
                medications.findAll(
                        spec,
                        PageRequest.of(
                                page, size, Sort.by(Sort.Direction.DESC, "startDate", "id")));
        return map(
                "items",
                result.getContent().stream().map(this::view).toList(),
                "total",
                result.getTotalElements(),
                "page",
                page,
                "size",
                size);
    }

    private Medication accessible(Long id) {
        Medication m =
                medications
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND, "Tratament inexistent."));
        access.patient(m.getPatient().getId());
        return m;
    }

    public Map<String, Object> detail(Long id) {
        return view(accessible(id));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('MEDIC','ADMIN')")
    public Map<String, Object> create(Long patientId, MedicationInput in) {
        Patient patient = access.writablePatient(patientId);
        var actor = access.current();
        var m = new Medication();
        m.setPatient(patient);
        m.setPrescribedBy(actor);
        m.setCreatedAt(LocalDateTime.now());
        apply(m, in, actor);
        return view(medications.saveAndFlush(m));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('MEDIC','ADMIN')")
    public Map<String, Object> update(Long id, MedicationInput in) {
        Medication m = accessible(id);
        access.writablePatient(m.getPatient().getId());
        if (in.version() == null)
            throw new IllegalArgumentException("Reîncarcă tratamentul înainte de salvare.");
        if (!Objects.equals(m.getVersion(), in.version()))
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Tratamentul a fost modificat între timp. Reîncarcă pagina și încearcă din"
                        + " nou.");
        apply(m, in, access.current());
        medications.flush();
        return view(m);
    }

    private void apply(Medication m, MedicationInput in, User actor) {
        if (in.startDate() == null || in.status() == null || !STATUSES.contains(in.status()))
            throw new IllegalArgumentException("Completează perioada și starea tratamentului.");
        if (in.endDate() != null && in.endDate().isBefore(in.startDate()))
            throw new IllegalArgumentException(
                    "Data încheierii nu poate fi înaintea datei de început.");
        m.setMedicineName(required(in.medicineName(), 120, "Medicamentul"));
        m.setDose(required(in.dose(), 100, "Doza"));
        m.setFrequency(required(in.frequency(), 120, "Frecvența"));
        String instructions = in.instructions() == null ? "" : in.instructions().trim();
        if (instructions.length() > 1000)
            throw new IllegalArgumentException(
                    "Instrucțiunile pot avea maximum 1000 de caractere.");
        m.setInstructions(instructions);
        m.setStartDate(in.startDate());
        m.setEndDate(in.endDate());
        m.setStatus(in.status());
        m.setUpdatedBy(actor);
        m.setUpdatedAt(LocalDateTime.now());
    }

    private String required(String value, int max, String label) {
        String s = value == null ? "" : value.trim();
        if (s.isEmpty() || s.length() > max)
            throw new IllegalArgumentException(
                    label + ": completează între 1 și " + max + " de caractere.");
        return s;
    }

    private String name(User u) {
        return u.getFullName() == null ? u.getUsername() : u.getFullName();
    }

    private Map<String, Object> view(Medication m) {
        LocalDate today = LocalDate.now();
        String period =
                m.getStartDate().isAfter(today)
                        ? "PLANIFICATA"
                        : m.getEndDate() != null && m.getEndDate().isBefore(today)
                                ? "PERIOADA_INCHEIATA"
                                : "IN_DESFASURARE";
        return map(
                "id",
                m.getId(),
                "patientId",
                m.getPatient().getId(),
                "patientName",
                m.getPatient().getFullName(),
                "patientArchived",
                m.getPatient().isArchived(),
                "medicineName",
                m.getMedicineName(),
                "dose",
                m.getDose(),
                "frequency",
                m.getFrequency(),
                "instructions",
                m.getInstructions(),
                "startDate",
                m.getStartDate(),
                "endDate",
                m.getEndDate(),
                "status",
                m.getStatus(),
                "period",
                period,
                "prescribedBy",
                name(m.getPrescribedBy()),
                "updatedBy",
                name(m.getUpdatedBy()),
                "createdAt",
                m.getCreatedAt(),
                "updatedAt",
                m.getUpdatedAt(),
                "version",
                m.getVersion());
    }
}
