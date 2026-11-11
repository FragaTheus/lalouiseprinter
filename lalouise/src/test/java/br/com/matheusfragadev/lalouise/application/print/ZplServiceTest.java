package br.com.matheusfragadev.lalouise.application.print;

import br.com.matheusfragadev.lalouise.application.print.utils.command.ZplGenerateCommand;
import br.com.matheusfragadev.lalouise.domain.label.vo.Lot;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ZplServiceTest {
    @Test
    void printsExpiryDateAndTimeInSaoPaulo() {
        var command = new ZplGenerateCommand(Lot.generate(), Instant.parse("2026-11-12T02:30:00Z"),
                Instant.parse("2026-11-11T18:30:00Z"), "Restaurante", "Setor", "Sushi", "Pessoa",
                UUID.randomUUID(), UUID.randomUUID());
        String zpl = new ZplService().generate(command, 1);
        assertTrue(zpl.contains("Val: 11/11/2026 23:30"));
        assertTrue(zpl.contains("Hora: 15:30"));
    }
}
