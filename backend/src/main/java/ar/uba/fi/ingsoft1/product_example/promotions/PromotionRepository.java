package ar.uba.fi.ingsoft1.product_example.promotions;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

interface PromotionRepository extends JpaRepository<Promotion, Long> {
    Optional<Promotion> findByName(String name);
}