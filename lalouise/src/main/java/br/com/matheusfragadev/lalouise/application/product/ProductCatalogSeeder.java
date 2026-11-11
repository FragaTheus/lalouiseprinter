package br.com.matheusfragadev.lalouise.application.product;

import br.com.matheusfragadev.lalouise.domain.product.entity.Product;
import br.com.matheusfragadev.lalouise.domain.product.repository.DefaultProductRepository;
import br.com.matheusfragadev.lalouise.domain.product.repository.ProductRepository;
import br.com.matheusfragadev.lalouise.domain.product.vo.ProductName;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductCatalogSeeder {

    private final DefaultProductRepository defaultProductRepository;
    private final ProductRepository productRepository;

    @Transactional
    public void seed(UUID restaurantId) {
        var catalog = defaultProductRepository.findAll();
        if (catalog.isEmpty()) {
            throw new IllegalStateException("O catálogo padrão de produtos está vazio.");
        }

        Set<String> existingNames = productRepository.findAllByRestaurantId(restaurantId).stream()
                .map(product -> product.getName().value().trim())
                .collect(Collectors.toSet());

        var productsToCreate = catalog.stream()
                .filter(defaultProduct -> !existingNames.contains(defaultProduct.getName().trim()))
                .map(defaultProduct -> new Product(
                        new ProductName(defaultProduct.getName()),
                        defaultProduct.getCategory(),
                        restaurantId
                ))
                .toList();

        if (!productsToCreate.isEmpty()) {
            productRepository.saveAll(productsToCreate);
        }
    }
}
