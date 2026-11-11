package br.com.matheusfragadev.lalouise.application.product;

import br.com.matheusfragadev.lalouise.domain.product.entity.DefaultProduct;
import br.com.matheusfragadev.lalouise.domain.product.entity.Product;
import br.com.matheusfragadev.lalouise.domain.product.enums.Category;
import br.com.matheusfragadev.lalouise.domain.product.repository.DefaultProductRepository;
import br.com.matheusfragadev.lalouise.domain.product.repository.ProductRepository;
import br.com.matheusfragadev.lalouise.domain.product.vo.ProductName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductCatalogSeederTest {

    @Mock
    private DefaultProductRepository defaultProductRepository;

    @Mock
    private ProductRepository productRepository;

    @Captor
    private ArgumentCaptor<Iterable<Product>> productsCaptor;

    @InjectMocks
    private ProductCatalogSeeder seeder;

    @Test
    void seedShouldPreserveExistingProductsAndCreateOnlyMissingProducts() {
        UUID restaurantId = UUID.randomUUID();
        Product inactiveExistingProduct = new Product(
                new ProductName("Arroz"),
                Category.PROTEIN,
                restaurantId
        );
        inactiveExistingProduct.deactivate();

        when(defaultProductRepository.findAll()).thenReturn(List.of(
                new DefaultProduct("Arroz", Category.GRAINS),
                new DefaultProduct("Feijão", Category.GRAINS)
        ));
        when(productRepository.findAllByRestaurantId(restaurantId))
                .thenReturn(List.of(inactiveExistingProduct));

        seeder.seed(restaurantId);

        verify(productRepository).saveAll(productsCaptor.capture());
        List<Product> createdProducts = StreamSupport.stream(
                productsCaptor.getValue().spliterator(),
                false
        ).toList();
        assertEquals(1, createdProducts.size());
        assertEquals("Feijão", createdProducts.get(0).getName().value());
        assertEquals(Category.GRAINS, createdProducts.get(0).getCategory());
        assertFalse(inactiveExistingProduct.isActive());
        assertEquals(Category.PROTEIN, inactiveExistingProduct.getCategory());
    }

    @Test
    void seedShouldFailExplicitlyWhenDefaultCatalogIsEmpty() {
        when(defaultProductRepository.findAll()).thenReturn(List.of());

        assertThrows(IllegalStateException.class, () -> seeder.seed(UUID.randomUUID()));

        verifyNoInteractions(productRepository);
    }
}
