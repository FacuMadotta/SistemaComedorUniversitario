package ar.uba.fi.ingsoft1.product_example.menu;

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
        Menu m1 = new Menu("Hamburguesa", "Completa", 1800L, true, "00:10:00");
        Menu m2 = new Menu("Lasaña", "De verdura", 2000L, false, "00:20:00");

        menuRepository.saveAll(List.of(m1, m2));

        List<Menu> available = menuRepository.findByDisponibilityTrue();

        assertThat(available)
            .hasSize(1)
            .first()
            .extracting(Menu::getName)
            .isEqualTo("Hamburguesa");
    }
}
