package ar.uba.fi.ingsoft1.product_example.promotions;

import org.springframework.data.jpa.repository.JpaRepository;

interface PromotionRepository extends JpaRepository<Promotion, Long> {

}