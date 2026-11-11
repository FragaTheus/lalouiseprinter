package br.com.matheusfragadev.lalouise.infra.controller.product;

import br.com.matheusfragadev.lalouise.domain.product.enums.Category;
import br.com.matheusfragadev.lalouise.infra.controller.product.utils.dto.request.ChangeCategoryRequest;
import br.com.matheusfragadev.lalouise.infra.controller.product.utils.dto.request.CreateProductRequest;
import br.com.matheusfragadev.lalouise.infra.controller.product.utils.dto.response.ProductInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProductCategoryJsonTest {

    private final JsonMapper mapper = new JsonMapper();

    @ParameterizedTest
    @EnumSource(value = Category.class, names = {"DRY", "OILS"})
    void shouldDeserializeRequestsAndSerializeResponse(Category category) {
        String categoryJson = "\"%s\"".formatted(category.name());
        CreateProductRequest create = mapper.readValue(
                "{\"name\":\"Produto Teste\",\"category\":%s}".formatted(categoryJson),
                CreateProductRequest.class
        );
        ChangeCategoryRequest change = mapper.readValue(
                "{\"category\":%s}".formatted(categoryJson), ChangeCategoryRequest.class
        );
        ProductInfo response = new ProductInfo(UUID.randomUUID(), "Produto Teste", category,
                true, UUID.randomUUID(), Instant.now(), Instant.now());

        assertEquals(category, create.category());
        assertEquals(category, change.category());
        assertEquals(category.name(), mapper.readTree(mapper.writeValueAsString(response)).get("category").asString());
    }
}
