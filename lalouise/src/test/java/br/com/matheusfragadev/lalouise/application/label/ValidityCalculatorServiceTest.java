package br.com.matheusfragadev.lalouise.application.label;

import br.com.matheusfragadev.lalouise.application.label.exception.ValidityCalculationException;
import br.com.matheusfragadev.lalouise.domain.product.enums.Category;
import br.com.matheusfragadev.lalouise.domain.sector.enums.Storage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

class ValidityCalculatorServiceTest {

    private ValidityCalculatorService service;

    @BeforeEach
    void setUp() {
        service = new ValidityCalculatorService();
    }

    // --- Fallback: categorias sem regra específica devem usar base por storage ---

    @Test
    void shouldReturn1DayForAmbientWhenCategoryHasNoSpecificRule() {
        Instant before = Instant.now();
        Instant result = service.calculate(Category.VEGETABLE, Storage.AMBIENT);
        Instant after = Instant.now();

        assertBetween(result, before.plus(1, ChronoUnit.DAYS), after.plus(1, ChronoUnit.DAYS));
    }

    @Test
    void shouldReturn3DaysForRefrigeratedWhenCategoryHasNoSpecificRule() {
        Instant before = Instant.now();
        Instant result = service.calculate(Category.VEGETABLE, Storage.REFRIGERATED);
        Instant after = Instant.now();

        assertBetween(result, before.plus(3, ChronoUnit.DAYS), after.plus(3, ChronoUnit.DAYS));
    }

    @Test
    void shouldReturn10DaysForFrozenWhenCategoryHasNoSpecificRule() {
        Instant before = Instant.now();
        Instant result = service.calculate(Category.GRAINS, Storage.FROZEN);
        Instant after = Instant.now();

        assertBetween(result, before.plus(10, ChronoUnit.DAYS), after.plus(10, ChronoUnit.DAYS));
    }

    @Test
    void shouldReturn30DaysForDeepFrozenWhenCategoryHasNoSpecificRule() {
        Instant before = Instant.now();
        Instant result = service.calculate(Category.VEGETABLE, Storage.DEEP_FROZEN);
        Instant after = Instant.now();

        assertBetween(result, before.plus(30, ChronoUnit.DAYS), after.plus(30, ChronoUnit.DAYS));
    }

    // --- Regras específicas antigas continuam desativadas ---
    // Estes testes serão reativados com valores corretos quando a consultora retornar os novos prazos.

    @Test
    void shouldReturn3DaysForSeafoodRefrigeratedUsingFallback() {
        Instant before = Instant.now();
        Instant result = service.calculate(Category.SEAFOOD, Storage.REFRIGERATED);
        Instant after = Instant.now();

        assertBetween(result, before.plus(3, ChronoUnit.DAYS), after.plus(3, ChronoUnit.DAYS));
    }

    @Test
    void shouldReturn1DayForSeafoodAmbientUsingFallback() {
        Instant before = Instant.now();
        Instant result = service.calculate(Category.SEAFOOD, Storage.AMBIENT);
        Instant after = Instant.now();

        assertBetween(result, before.plus(1, ChronoUnit.DAYS), after.plus(1, ChronoUnit.DAYS));
    }

    @Test
    void shouldReturn10DaysForSeafoodFrozenUsingFallback() {
        Instant before = Instant.now();
        Instant result = service.calculate(Category.SEAFOOD, Storage.FROZEN);
        Instant after = Instant.now();

        assertBetween(result, before.plus(10, ChronoUnit.DAYS), after.plus(10, ChronoUnit.DAYS));
    }

    @Test
    void shouldReturn30DaysForSeafoodDeepFrozenUsingFallback() {
        Instant before = Instant.now();
        Instant result = service.calculate(Category.SEAFOOD, Storage.DEEP_FROZEN);
        Instant after = Instant.now();

        assertBetween(result, before.plus(30, ChronoUnit.DAYS), after.plus(30, ChronoUnit.DAYS));
    }

    @ParameterizedTest
    @CsvSource({"AMBIENT, 30", "REFRIGERATED, 60", "FROZEN, 60", "DEEP_FROZEN, 90"})
    void shouldUseDryCategoryValidity(Storage storage, int days) {
        Instant before = Instant.now();
        Instant result = service.calculate(Category.DRY, storage);
        Instant after = Instant.now();

        assertBetween(result, before.plus(days, ChronoUnit.DAYS), after.plus(days, ChronoUnit.DAYS));
    }

    // --- Categorias sem regras específicas continuam usando o fallback ---

    @ParameterizedTest
    @EnumSource(value = Category.class, names = {"DRY", "SHARI", "SUSHI"}, mode = EnumSource.Mode.EXCLUDE)
    void shouldUseFallbackForCategoriesWithoutSpecificRules(Category category) {
        for (Storage storage : Storage.values()) {
            int days = switch (storage) {
                case DRY -> 15;
                case AMBIENT -> 1;
                case REFRIGERATED -> 3;
                case FROZEN -> 10;
                case DEEP_FROZEN -> 30;
            };
            Instant before = Instant.now();
            Instant result = service.calculate(category, storage);
            Instant after = Instant.now();
            assertBetween(result, before.plus(days, ChronoUnit.DAYS), after.plus(days, ChronoUnit.DAYS));
        }

    }

    @ParameterizedTest
    @EnumSource(Category.class)
    void shouldUseFifteenDaysInDryStorageForEveryCategory(Category category) {
        Instant reference = Instant.parse("2026-11-11T23:30:00Z");
        assertEquals(reference.plus(15, ChronoUnit.DAYS), service.calculate(category, Storage.DRY, reference));
    }

    @ParameterizedTest
    @EnumSource(value = Category.class, names = {"SHARI", "SUSHI"})
    void shouldUseEightHoursForEveryStorageExceptDry(Category category) {
        Instant reference = Instant.parse("2026-11-11T23:30:00Z");
        for (Storage storage : Storage.values()) {
            if (storage == Storage.DRY) continue;
            assertEquals(reference.plus(8, ChronoUnit.HOURS), service.calculate(category, storage, reference));
        }
    }

    // --- Exceções por nulos ---

    @Test
    void shouldThrowWhenCategoryIsNull() {
        ValidityCalculationException ex = assertThrows(
                ValidityCalculationException.class,
                () -> service.calculate(null, Storage.REFRIGERATED)
        );
        assertEquals("Categoria do produto não pode ser nula.", ex.getMessage());
    }

    @Test
    void shouldThrowWhenStorageIsNull() {
        ValidityCalculationException ex = assertThrows(
                ValidityCalculationException.class,
                () -> service.calculate(Category.PROTEIN, null)
        );
        assertEquals("Tipo de armazenamento não pode ser nulo.", ex.getMessage());
    }

    // --- Helper ---

    private void assertBetween(Instant result, Instant from, Instant to) {
        assertFalse(result.isBefore(from), "Expected result >= " + from + " but was " + result);
        assertFalse(result.isAfter(to),    "Expected result <= " + to   + " but was " + result);
    }
}
