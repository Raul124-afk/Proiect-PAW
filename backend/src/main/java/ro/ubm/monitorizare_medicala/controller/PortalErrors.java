package ro.ubm.monitorizare_medicala.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestControllerAdvice(
        assignableTypes = {
            PortalController.class,
            VitalSignsController.class,
            MedicationController.class
        })
public class PortalErrors {
    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    public ResponseEntity<?> validation(
            org.springframework.web.bind.MethodArgumentNotValidException e) {
        return ResponseEntity.badRequest()
                .body(
                        Map.of(
                                "message",
                                e.getBindingResult().getAllErrors().stream()
                                        .map(
                                                org.springframework.context.support
                                                                .DefaultMessageSourceResolvable
                                                        ::getDefaultMessage)
                                        .filter(java.util.Objects::nonNull)
                                        .sorted()
                                        .collect(java.util.stream.Collectors.joining(" "))));
    }

    @ExceptionHandler(org.springframework.orm.ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<?> concurrentEdit() {
        return ResponseEntity.status(409)
                .body(
                        Map.of(
                                "message",
                                "Tratamentul a fost modificat între timp. Reîncarcă pagina înainte"
                                    + " de salvare."));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> invalid(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> status(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode())
                .body(
                        Map.of(
                                "message",
                                e.getReason() == null ? "Cerere invalidă." : e.getReason()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> denied(AccessDeniedException e) {
        return ResponseEntity.status(403).body(Map.of("message", e.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> conflict() {
        return ResponseEntity.status(409)
                .body(
                        Map.of(
                                "message",
                                "Datele au fost modificate simultan sau există deja. Reîncarcă"
                                        + " lista."));
    }

    @ExceptionHandler({
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<?> malformed() {
        return ResponseEntity.badRequest()
                .body(Map.of("message", "Date invalide. Verifică valorile și formatul datelor."));
    }
}
