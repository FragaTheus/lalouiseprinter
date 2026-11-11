package br.com.matheusfragadev.lalouise.domain.label.entity;

import br.com.matheusfragadev.lalouise.domain.auditory.Auditory;
import br.com.matheusfragadev.lalouise.domain.label.enums.Status;
import br.com.matheusfragadev.lalouise.domain.label.exceptions.InvalidLabelStateException;
import br.com.matheusfragadev.lalouise.domain.label.vo.Lot;
import br.com.matheusfragadev.lalouise.domain.sector.enums.Storage;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Table(name = "labels")
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Label extends Auditory {

    @Column(name = "restaurant_id")
    private UUID restaurantId;
    @Column(name = "sector_id")
    private UUID sectorId;
    @Column(name = "product_id")
    private UUID productId;
    @Column(name = "user_id")
    private UUID userId;
    @Column(name = "validate_date")
    private Instant validateDate;
    @Enumerated(EnumType.STRING)
    @Column(name = "storage")
    private Storage storage;
    @Column(name = "alert_window_hours")
    private Integer alertWindowHours;
    @Column(name = "validity_started_at")
    private Instant validityStartedAt;
    @Embedded
    private Lot lot;
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private Status status = Status.ACTIVE;

    public Label(UUID restaurantId, UUID sectorId, UUID productId, UUID userId, Instant validateDate) {
        this.restaurantId = restaurantId;
        this.sectorId = sectorId;
        this.productId = productId;
        this.userId = userId;
        this.validateDate = validateDate;
        this.lot = Lot.generate();
    }

    public Label(UUID restaurantId, UUID sectorId, UUID productId, UUID userId, Instant validateDate,
                 Storage storage, int alertWindowHours, Instant validityStartedAt) {
        this(restaurantId, sectorId, productId, userId, validateDate);
        this.storage = storage;
        this.alertWindowHours = alertWindowHours;
        this.validityStartedAt = validityStartedAt;
    }

    private Label(UUID restaurantId, UUID sectorId, UUID productId, UUID userId, Instant validateDate, Lot lot,
                  Storage storage, Integer alertWindowHours, Instant validityStartedAt) {
        this.restaurantId = restaurantId;
        this.sectorId = sectorId;
        this.productId = productId;
        this.userId = userId;
        this.validateDate = validateDate;
        this.lot = lot;
        this.storage = storage;
        this.alertWindowHours = alertWindowHours;
        this.validityStartedAt = validityStartedAt;
    }

    public Label reprint(
            UUID sectorId,
            UUID userId,
            Instant validateDate,
            Storage storage,
            Integer alertWindowHours,
            Instant validityStartedAt
    ) {
        if (this.status.equals(Status.DISCARDED) || this.status.equals(Status.EXPIRED)) {
            throw new InvalidLabelStateException("Não é possível reimprimir uma etiqueta descartada ou vencida.");
        }
        this.status = Status.DISCARDED;
        return new Label(
                this.restaurantId,
                sectorId,
                this.productId,
                userId,
                validateDate,
                this.lot,
                storage,
                alertWindowHours,
                validityStartedAt
        );
    }

    public int alertWindowHours() {
        return alertWindowHours == null ? 72 : alertWindowHours;
    }

    public void changeStatus(Status status) {
        if (this.status == status) return;
        this.status = status;
    }

}