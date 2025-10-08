package ar.uba.fi.ingsoft1.product_example.menu;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MenuTest {

    @Test
    void hasStock_returnsDisponibility() {
        Menu menu = new Menu("Prueba", "desc", 100L, true, "00:05:00");
        assertThat(menu.hasStock()).isTrue();

        menu.setDisponibility(false);
        assertThat(menu.hasStock()).isFalse();
    }
}
