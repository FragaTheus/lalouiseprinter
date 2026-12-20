package br.com.matheusfragadev.lalouise.application.label;

import br.com.matheusfragadev.lalouise.application.label.exception.ValidityCalculationException;
import br.com.matheusfragadev.lalouise.domain.product.enums.Category;
import br.com.matheusfragadev.lalouise.domain.sector.enums.Storage;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.Duration;
import java.util.EnumMap;
import java.util.Map;

@Service
public class ValidityCalculatorService {

    private static final Duration DRY_STORAGE_VALIDITY = Duration.ofDays(15);

    private static final Map<Storage, Duration> FALLBACK = new EnumMap<>(Storage.class);

    private static final Map<Category, Map<Storage, Duration>> RULES = new EnumMap<>(Category.class);

    static {
        FALLBACK.put(Storage.DRY,          DRY_STORAGE_VALIDITY);
        FALLBACK.put(Storage.AMBIENT,      Duration.ofDays(1));
        FALLBACK.put(Storage.REFRIGERATED, Duration.ofDays(3));
        FALLBACK.put(Storage.FROZEN,       Duration.ofDays(10));
        FALLBACK.put(Storage.DEEP_FROZEN,  Duration.ofDays(30));

        Map<Storage, Duration> dry = new EnumMap<>(Storage.class);
        dry.put(Storage.AMBIENT, Duration.ofDays(30));
        dry.put(Storage.REFRIGERATED, Duration.ofDays(60));
        dry.put(Storage.FROZEN, Duration.ofDays(60));
        dry.put(Storage.DEEP_FROZEN, Duration.ofDays(90));
        RULES.put(Category.DRY, dry);

//----- REGRAS ANTERIORES DESATIVADAS ATE RETORNO DE NOVOS PRAZOS DA CONSULTORA -----
//        Map<Storage, Integer> seafood = new EnumMap<>(Storage.class);
//        seafood.put(Storage.AMBIENT,       1);
//        seafood.put(Storage.REFRIGERATED,  2);
//        seafood.put(Storage.FROZEN,        7);
//        seafood.put(Storage.DEEP_FROZEN,   20);
//        RULES.put(Category.SEAFOOD, seafood);
//
//        Map<Storage, Integer> protein = new EnumMap<>(Storage.class);
//        protein.put(Storage.AMBIENT,       1);
//        protein.put(Storage.REFRIGERATED,  2);
//        protein.put(Storage.FROZEN,        8);
//        protein.put(Storage.DEEP_FROZEN,   25);
//        RULES.put(Category.PROTEIN, protein);
//
//        Map<Storage, Integer> sauces = new EnumMap<>(Storage.class);
//        sauces.put(Storage.AMBIENT,        1);
//        sauces.put(Storage.REFRIGERATED,   3);
//        sauces.put(Storage.FROZEN,         15);
//        sauces.put(Storage.DEEP_FROZEN,    30);
//        RULES.put(Category.SAUCES, sauces);
//
//        Map<Storage, Integer> pasta = new EnumMap<>(Storage.class);
//        pasta.put(Storage.AMBIENT,         1);
//        pasta.put(Storage.REFRIGERATED,    2);
//        pasta.put(Storage.FROZEN,          10);
//        pasta.put(Storage.DEEP_FROZEN,     30);
//        RULES.put(Category.PASTA, pasta);
    }

    public Instant calculate(Category category, Storage storage) {
        return calculate(category, storage, Instant.now());
    }

    public Instant calculate(Category category, Storage storage, Instant reference) {
        if (category == null) {
            throw new ValidityCalculationException("Categoria do produto não pode ser nula.");
        }
        if (storage == null) {
            throw new ValidityCalculationException("Tipo de armazenamento não pode ser nulo.");
        }
        if (reference == null) {
            throw new ValidityCalculationException("Data de referência não pode ser nula.");
        }

        if (storage == Storage.DRY) {
            return reference.plus(DRY_STORAGE_VALIDITY);
        }

        if (category == Category.SHARI || category == Category.SUSHI) {
            return reference.plus(Duration.ofHours(8));
        }

        Map<Storage, Duration> categoryRules = RULES.getOrDefault(category, FALLBACK);
        Duration validity = categoryRules.getOrDefault(storage, FALLBACK.get(storage));

        if (validity == null) {
            throw new ValidityCalculationException(
                    "Não foi possível calcular a validade para categoria [%s] e armazenamento [%s]."
                            .formatted(category, storage)
            );
        }

        return reference.plus(validity);
    }
}
