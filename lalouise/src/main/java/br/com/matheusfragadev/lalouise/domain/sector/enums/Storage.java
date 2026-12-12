package br.com.matheusfragadev.lalouise.domain.sector.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Storage {
    DRY("Seco"),
    AMBIENT("Ambiente"),
    REFRIGERATED("Refrigerado"),
    FROZEN("Congelado"),
    DEEP_FROZEN("Hipercongelado");

    private final String label;

    public int level() {
        return switch (this) {
            case DRY, AMBIENT -> 0;
            case REFRIGERATED -> 1;
            case FROZEN -> 2;
            case DEEP_FROZEN -> 3;
        };
    }
}
