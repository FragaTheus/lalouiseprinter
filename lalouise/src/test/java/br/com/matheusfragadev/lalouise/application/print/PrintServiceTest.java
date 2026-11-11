package br.com.matheusfragadev.lalouise.application.print;

import br.com.matheusfragadev.lalouise.application.label.LabelService;
import br.com.matheusfragadev.lalouise.application.label.ValidityCalculatorService;
import br.com.matheusfragadev.lalouise.application.print.utils.command.GeneraleLabelForNewLocationCommand;
import br.com.matheusfragadev.lalouise.application.print.utils.command.PrintLabelCommand;
import br.com.matheusfragadev.lalouise.application.print.utils.command.ReprintLabelCommand;
import br.com.matheusfragadev.lalouise.application.print.utils.command.ZplGenerateCommand;
import br.com.matheusfragadev.lalouise.application.product.ProductService;
import br.com.matheusfragadev.lalouise.application.restaurant.RestaurantService;
import br.com.matheusfragadev.lalouise.application.sector.SectorService;
import br.com.matheusfragadev.lalouise.application.user.profile.registry.UserServiceRegistry;
import br.com.matheusfragadev.lalouise.domain.label.entity.Label;
import br.com.matheusfragadev.lalouise.domain.label.enums.Status;
import br.com.matheusfragadev.lalouise.domain.label.exceptions.InvalidLabelStateException;
import br.com.matheusfragadev.lalouise.domain.product.entity.Product;
import br.com.matheusfragadev.lalouise.domain.product.enums.Category;
import br.com.matheusfragadev.lalouise.domain.product.vo.ProductName;
import br.com.matheusfragadev.lalouise.domain.restaurant.entity.Restaurant;
import br.com.matheusfragadev.lalouise.domain.restaurant.vo.RestaurantName;
import br.com.matheusfragadev.lalouise.domain.sector.entity.Sector;
import br.com.matheusfragadev.lalouise.domain.sector.enums.Storage;
import br.com.matheusfragadev.lalouise.domain.sector.vo.SectorName;
import br.com.matheusfragadev.lalouise.infra.context.restaurant.RestaurantContext;
import br.com.matheusfragadev.lalouise.infra.context.sector.SectorContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PrintServiceTest {
    @Mock private LabelService labelService;
    @Mock private PrintJobService printJobService;
    @Mock private ZplService zplService;
    @Mock private ProductService productService;
    @Mock private RestaurantService restaurantService;
    @Mock private SectorService sectorService;
    @Mock private UserServiceRegistry userServiceRegistry;

    private final UUID restaurantId = UUID.randomUUID();
    private final UUID sectorId = UUID.randomUUID();
    private final UUID productId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();
    private final UUID labelId = UUID.randomUUID();
    private PrintService service;

    @BeforeEach
    void setUp() {
        RestaurantContext.set(restaurantId);
        SectorContext.set(sectorId);
        service = new PrintService(labelService, printJobService, zplService, productService,
                restaurantService, sectorService, new ValidityCalculatorService(), userServiceRegistry);
    }

    @AfterEach
    void clearContext() {
        RestaurantContext.clear();
        SectorContext.clear();
    }

    @ParameterizedTest
    @CsvSource({"DRY, AMBIENT, 30", "DRY, REFRIGERATED, 60", "DRY, FROZEN, 60", "DRY, DEEP_FROZEN, 90",
            "OILS, AMBIENT, 1", "OILS, REFRIGERATED, 3", "OILS, FROZEN, 10", "OILS, DEEP_FROZEN, 30"})
    void printCalculatesCategoryValidity(Category category, Storage storage, int days) {
        setUpPrintDependencies(category);
        when(labelService.save(any(Label.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Instant before = Instant.now();
        Label label = service.print(new PrintLabelCommand(productId, userId, storage, 1));
        assertValidity(label, before, Instant.now(), days);
        verify(zplService).generate(argThat(command -> command.validateDate().equals(label.getValidateDate())), eq(1));
    }

    @ParameterizedTest
    @CsvSource({"DRY, AMBIENT, 30", "DRY, REFRIGERATED, 60", "DRY, FROZEN, 60", "DRY, DEEP_FROZEN, 90",
            "OILS, AMBIENT, 1", "OILS, REFRIGERATED, 3", "OILS, FROZEN, 10", "OILS, DEEP_FROZEN, 30"})
    void newLocationCalculatesValidityAndPreservesLot(Category category, Storage storage, int days) {
        setUpPrintDependencies(category);
        Storage previous = storage == Storage.AMBIENT ? Storage.REFRIGERATED : Storage.AMBIENT;
        Label original = new Label(restaurantId, sectorId, productId, userId,
                Instant.now().plus(1, ChronoUnit.DAYS), previous, 72, Instant.now());
        when(labelService.getLabel(labelId)).thenReturn(original);
        when(labelService.save(any(Label.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Instant before = Instant.now();
        Label label = service.generateLabelForNewLocation(
                new GeneraleLabelForNewLocationCommand(labelId, userId, storage, 1));
        assertValidity(label, before, Instant.now(), days);
        assertEquals(original.getLot(), label.getLot());
        assertEquals(Status.DISCARDED, original.getStatus());
        verify(zplService).generate(argThat(command -> command.validateDate().equals(label.getValidateDate())), eq(1));
    }

    @Test
    void reprintKeepsExistingValidity() {
        setUpPrintDependencies(Category.DRY);
        Instant existingDate = Instant.now().plus(5, ChronoUnit.DAYS);
        Label original = new Label(restaurantId, sectorId, productId, userId, existingDate);
        when(labelService.getLabel(labelId)).thenReturn(original);
        Label label = service.reprint(new ReprintLabelCommand(labelId, userId, 1));
        assertSame(original, label);
        assertEquals(existingDate, label.getValidateDate());
        verify(labelService, never()).save(any());
        verify(zplService).generate(argThat(command -> command.validateDate().equals(existingDate)), eq(1));
    }

    @ParameterizedTest
    @MethodSource("shortLivedTransfers")
    void initialShortLivedLabelUsesOneReferenceInstant(Category category, Storage storage, Storage ignored) {
        setUpPrintDependencies(category);
        when(labelService.save(any(Label.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Label label = service.print(new PrintLabelCommand(productId, userId, storage, 1));
        assertEquals(label.getValidityStartedAt().plus(8, ChronoUnit.HOURS), label.getValidateDate());
        assertEquals(storage, label.getStorage());
        assertEquals(1, label.alertWindowHours());
        verify(zplService).generate(argThat(command -> command.createdAt().equals(label.getValidityStartedAt())
                && command.validateDate().equals(label.getValidateDate())), eq(1));
    }

    static Stream<Arguments> shortLivedTransfers() {
        return Stream.of(Category.SHARI, Category.SUSHI).flatMap(category ->
                Stream.of(Storage.values()).flatMap(from ->
                        Stream.of(Storage.values()).map(to -> Arguments.of(category, from, to))));
    }

    @ParameterizedTest
    @MethodSource("shortLivedTransfers")
    void shortLivedTransferRestartsOnlyWhenMovingUp(Category category, Storage from, Storage to) {
        setUpPrintDependencies(category);
        Instant originalStart = Instant.now().minusSeconds(60);
        Instant originalExpiry = originalStart.plus(8, ChronoUnit.HOURS);
        Label original = new Label(restaurantId, sectorId, productId, userId,
                originalExpiry, from, 1, originalStart);
        when(labelService.getLabel(labelId)).thenReturn(original);
        when(labelService.save(any(Label.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Instant before = Instant.now();
        Label result = service.generateLabelForNewLocation(
                new GeneraleLabelForNewLocationCommand(labelId, userId, to, 1));
        Instant after = Instant.now();
        if (to.level() > from.level()) {
            assertFalse(result.getValidateDate().isBefore(before.plus(8, ChronoUnit.HOURS)));
            assertFalse(result.getValidateDate().isAfter(after.plus(8, ChronoUnit.HOURS)));
            assertEquals(result.getValidityStartedAt().plus(8, ChronoUnit.HOURS), result.getValidateDate());
        } else {
            assertEquals(originalExpiry, result.getValidateDate());
            assertEquals(originalStart, result.getValidityStartedAt());
        }
        assertEquals(to, result.getStorage());
        assertEquals(1, result.alertWindowHours());
        assertEquals(original.getLot(), result.getLot());
    }

    @Test
    void legacyTransferPreservesExpiryAndRecordsDestination() {
        setUpPrintDependencies(Category.SUSHI);
        Instant expiry = Instant.now().plusSeconds(3600);
        Label original = new Label(restaurantId, sectorId, productId, userId, expiry);
        when(labelService.getLabel(labelId)).thenReturn(original);
        when(labelService.save(any(Label.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Label result = service.generateLabelForNewLocation(
                new GeneraleLabelForNewLocationCommand(labelId, userId, Storage.FROZEN, 1));
        assertEquals(expiry, result.getValidateDate());
        assertEquals(Storage.FROZEN, result.getStorage());
    }

    @Test
    void sameStoragePreservesOtherCategoryExpiry() {
        setUpPrintDependencies(Category.DRY);
        Instant expiry = Instant.now().plusSeconds(3600);
        Label original = new Label(restaurantId, sectorId, productId, userId, expiry,
                Storage.AMBIENT, 72, Instant.now());
        when(labelService.getLabel(labelId)).thenReturn(original);
        when(labelService.save(any(Label.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Label result = service.generateLabelForNewLocation(
                new GeneraleLabelForNewLocationCommand(labelId, userId, Storage.AMBIENT, 1));
        assertEquals(expiry, result.getValidateDate());
    }

    @Test
    void expiredInstantRejectsReprintEvenWhenStatusIsActive() {
        Label original = new Label(restaurantId, sectorId, productId, userId, Instant.now().minusSeconds(1));
        when(labelService.getLabel(labelId)).thenReturn(original);
        assertThrows(InvalidLabelStateException.class, () -> service.reprint(new ReprintLabelCommand(labelId, userId, 1)));
        verifyNoInteractions(printJobService);
    }

    @Test
    void expiredInstantRejectsTransferEvenWhenStatusIsActive() {
        Restaurant restaurant = mock(Restaurant.class);
        Sector sector = mock(Sector.class);
        when(restaurantService.getRestaurant(restaurantId)).thenReturn(restaurant);
        when(sectorService.getSector(sectorId)).thenReturn(sector);
        when(restaurant.isActive()).thenReturn(true);
        when(sector.isActive()).thenReturn(true);
        Label original = new Label(restaurantId, sectorId, productId, userId, Instant.now().minusSeconds(1));
        when(labelService.getLabel(labelId)).thenReturn(original);
        assertThrows(InvalidLabelStateException.class, () -> service.generateLabelForNewLocation(
                new GeneraleLabelForNewLocationCommand(labelId, userId, Storage.FROZEN, 1)));
        assertEquals(Status.ACTIVE, original.getStatus());
        verifyNoInteractions(printJobService);
    }

    private void setUpPrintDependencies(Category category) {
        Restaurant restaurant = mock(Restaurant.class);
        Sector sector = mock(Sector.class);
        when(restaurantService.getRestaurant(restaurantId)).thenReturn(restaurant);
        when(sectorService.getSector(sectorId)).thenReturn(sector);
        when(restaurant.isActive()).thenReturn(true);
        lenient().when(sector.isActive()).thenReturn(true);
        lenient().when(restaurant.getId()).thenReturn(restaurantId);
        lenient().when(sector.getId()).thenReturn(sectorId);
        when(restaurant.getName()).thenReturn(new RestaurantName("Restaurante"));
        when(sector.getName()).thenReturn(new SectorName("Cozinha"));
        Product product = new Product(new ProductName("Produto Teste"), category, restaurantId);
        when(productService.getProduct(productId)).thenReturn(product);
        when(userServiceRegistry.getUserName(userId)).thenReturn("Usuario");
        when(zplService.generate(any(ZplGenerateCommand.class), eq(1))).thenReturn("ZPL");
    }

    private void assertValidity(Label label, Instant before, Instant after, int days) {
        assertFalse(label.getValidateDate().isBefore(before.plus(days, ChronoUnit.DAYS)));
        assertFalse(label.getValidateDate().isAfter(after.plus(days, ChronoUnit.DAYS)));
    }
}
