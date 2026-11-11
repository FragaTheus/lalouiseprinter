package br.com.matheusfragadev.lalouise.domain.product.entity;

import br.com.matheusfragadev.lalouise.domain.product.enums.Category;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "default_products")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DefaultProduct {

    @Id
    @Column(length = 30)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Category category;

    public DefaultProduct(String name, Category category) {
        this.name = name;
        this.category = category;
    }
}
