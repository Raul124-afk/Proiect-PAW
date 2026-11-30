package ro.ubm.monitorizare_medicala.model;

import jakarta.persistence.*;

import lombok.*;

import java.time.*;

@Entity
@Table(name = "medications")
@Getter
@Setter
@NoArgsConstructor
public class Medication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "prescribed_by", nullable = false)
    private User prescribedBy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "updated_by", nullable = false)
    private User updatedBy;

    @Column(nullable = false, length = 120)
    private String medicineName;

    @Column(nullable = false, length = 100)
    private String dose;

    @Column(nullable = false, length = 120)
    private String frequency;

    @Column(nullable = false, length = 1000)
    private String instructions = "";

    @Column(nullable = false)
    private LocalDate startDate;

    private LocalDate endDate;

    @Column(nullable = false, length = 20)
    private String status = "ACTIVA";

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Version private Long version;
}
