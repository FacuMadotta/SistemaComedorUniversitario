package ar.uba.fi.ingsoft1.product_example.menu.menu;

import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class MenuRepositoryTest {

    @Autowired
    private MenuRepository menuRepository;

    @Test
    void findByDisponibilityTrue_returnsOnlyAvailableMenus() {
        Menu m1 = Menu.builder().name("Hamburguesa").description("Completa").price(1800L).disponibility(true).build();
        Menu m2 = Menu.builder().name("Lasaña").description("De verdura").price(2000L).disponibility(false).build();

        menuRepository.saveAll(List.of(m1, m2));

        List<Menu> available = menuRepository.findByDisponibilityTrue();

        assertThat(available)
            .hasSize(1)
            .first()
            .extracting(Menu::getName)
            .isEqualTo("Hamburguesa");
    }
}
