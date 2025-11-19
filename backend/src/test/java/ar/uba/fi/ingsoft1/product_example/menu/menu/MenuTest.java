package ar.uba.fi.ingsoft1.product_example.menu.menu;

import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MenuTest {

    @Test
    void hasStock_returnsDisponibility() {
        Menu menu = Menu.builder().name("Prueba").description("desc").price(100L).disponibility(true).build();
        assertThat(menu.hasStock()).isTrue();

        menu.setDisponibility(false);
        assertThat(menu.hasStock()).isFalse();
    }
}
