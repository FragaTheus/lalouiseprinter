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
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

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
        Label original = new Label(restaurantId, sectorId, productId, userId, Instant.now().plus(1, ChronoUnit.DAYS));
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
