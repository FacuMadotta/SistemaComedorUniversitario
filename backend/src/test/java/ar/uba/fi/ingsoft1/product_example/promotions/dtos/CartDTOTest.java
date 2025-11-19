package ar.uba.fi.ingsoft1.product_example.promotions.dtos;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CartDTOTest {

    @Test
    void builder_setsFieldsCorrectly() {
        MenuCartDTO m1 = MenuCartDTO.builder()
                .productId(1L)
                .quantity(2)
                .unitPrice(100.0)
                .build();

        MenuCartDTO m2 = MenuCartDTO.builder()
                .productId(2L)
                .quantity(1)
                .unitPrice(200.0)
                .build();

        CartDTO cart = CartDTO.builder()
                .totalAmount(400.0)
                .products(List.of(m1, m2))
                .build();

        assertThat(cart.getTotalAmount()).isEqualTo(400.0);
        assertThat(cart.getProducts())
                .hasSize(2)
                .containsExactly(m1, m2);
    }

    @Test
    void noArgsConstructor_andSetters_work() {
        CartDTO cart = new CartDTO();

        cart.setTotalAmount(150.0);
        cart.setProducts(List.of());

        assertThat(cart.getTotalAmount()).isEqualTo(150.0);
        assertThat(cart.getProducts()).isEmpty();
    }
}
