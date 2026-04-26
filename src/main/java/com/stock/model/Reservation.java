package com.stock.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @NotBlank(message = "Reserved by is required")
    @Column(name = "reserved_by", nullable = false)
    private String reservedBy;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Column(name = "reserved_quantity", nullable = false)
    private Integer reservedQuantity;

    @Column(length = 300)
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status;

    @Column(name = "reserved_at")
    private LocalDateTime reservedAt;

    @PrePersist
    protected void onCreate() {
        reservedAt = LocalDateTime.now();
        if (status == null) status = ReservationStatus.ACTIVE;
    }

    public enum ReservationStatus {
        ACTIVE, COMPLETED, CANCELLED
    }
}
