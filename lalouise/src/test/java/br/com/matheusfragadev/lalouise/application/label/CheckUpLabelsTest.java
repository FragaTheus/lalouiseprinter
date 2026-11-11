package br.com.matheusfragadev.lalouise.application.label;

import br.com.matheusfragadev.lalouise.domain.label.entity.Label;
import br.com.matheusfragadev.lalouise.domain.label.enums.Status;
import br.com.matheusfragadev.lalouise.domain.sector.enums.Storage;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CheckUpLabelsTest {
    private final Instant now = Instant.parse("2026-11-11T12:00:00Z");

    private Label label(Instant expiration, int hours) {
        return new Label(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                expiration, Storage.AMBIENT, hours, now);
    }

    @Test
    void usesExactInstantAndOneHourWindow() {
        assertEquals(Status.ACTIVE, CheckUpLabels.statusAt(label(now.plusSeconds(3601), 1), now));
        assertEquals(Status.EXPIRING, CheckUpLabels.statusAt(label(now.plusSeconds(3600), 1), now));
        assertEquals(Status.EXPIRING, CheckUpLabels.statusAt(label(now.plusSeconds(1), 1), now));
        assertEquals(Status.EXPIRED, CheckUpLabels.statusAt(label(now, 1), now));
        assertEquals(Status.EXPIRED, CheckUpLabels.statusAt(label(now.minusSeconds(1), 1), now));
    }

    @Test
    void legacyLabelsKeepThreeDayWindow() {
        Label legacy = new Label(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                now.plusSeconds(72 * 3600));
        assertEquals(Status.EXPIRING, CheckUpLabels.statusAt(legacy, now));
        assertEquals(Status.ACTIVE, CheckUpLabels.statusAt(legacy, now.minusSeconds(1)));
    }

    @Test
    void scheduledScansUseEightHourIntervalsInSaoPaulo() throws NoSuchMethodException {
        Scheduled schedule = LabelExpirationJob.class.getMethod("checkAllRestaurantLabels")
                .getAnnotation(Scheduled.class);
        assertEquals("0 0 7,15,23 * * *", schedule.cron());
        assertEquals("America/Sao_Paulo", schedule.zone());
    }
}
