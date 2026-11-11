package br.com.matheusfragadev.lalouise.domain.product.repository;

import br.com.matheusfragadev.lalouise.domain.product.entity.DefaultProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DefaultProductRepository extends JpaRepository<DefaultProduct, String> {
}
