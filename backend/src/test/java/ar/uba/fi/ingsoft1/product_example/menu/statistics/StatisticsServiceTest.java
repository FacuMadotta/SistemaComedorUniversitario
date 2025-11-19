package ar.uba.fi.ingsoft1.product_example.menu.statistics;

import ar.uba.fi.ingsoft1.product_example.menu.dtos.PeriodDemandDTO;
import ar.uba.fi.ingsoft1.product_example.menu.dtos.ProductConsumptionDTO;
import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.menu.order.OrderRepository;
import ar.uba.fi.ingsoft1.product_example.menu.order.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class StatisticsServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private MenuRepository menuRepository;

    @InjectMocks
    private StatisticsService statisticsService;

    private ZonedDateTime from;
    private ZonedDateTime to;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ZoneId ba = ZoneId.of("America/Argentina/Buenos_Aires");
        from = ZonedDateTime.of(2025, 1, 1, 0, 0, 0, 0, ba);
        to   = ZonedDateTime.of(2025, 1, 2, 0, 0, 0, 0, ba);
    }

    @Test
    void getProductConsumption_delegatesToRepository() {
        List<ProductConsumptionDTO> mockList = List.of(
                new ProductConsumptionDTO("Pizza", 10L),
                new ProductConsumptionDTO("Milanesa", 5L)
        );

        when(orderRepository.getProductConsumptionReport(OrderStatus.ENTREGADO, from, to))
                .thenReturn(mockList);

        List<ProductConsumptionDTO> result = statisticsService.getProductConsumption(from, to);

        assertThat(result).isEqualTo(mockList);
        verify(orderRepository).getProductConsumptionReport(OrderStatus.ENTREGADO, from, to);
    }

    @Test
    void getTopProducts_returnsFirstNElements() {
        List<ProductConsumptionDTO> mockList = List.of(
                new ProductConsumptionDTO("Pizza", 10L),
                new ProductConsumptionDTO("Milanesa", 8L),
                new ProductConsumptionDTO("Ensalada", 3L)
        );

        when(orderRepository.getProductConsumptionReport(OrderStatus.ENTREGADO, from, to))
                .thenReturn(mockList);

        List<ProductConsumptionDTO> top2 = statisticsService.getTopProducts(2, from, to);

        assertThat(top2)
                .hasSize(2)
                .extracting(ProductConsumptionDTO::getProducto)
                .containsExactly("Pizza", "Milanesa");
    }

    @Test
    void getTopProducts_whenNLessOrEqualZero_defaultsTo5ButReturnsAllIfLess() {
        List<ProductConsumptionDTO> mockList = List.of(
                new ProductConsumptionDTO("Pizza", 10L),
                new ProductConsumptionDTO("Milanesa", 8L),
                new ProductConsumptionDTO("Ensalada", 3L)
        );

        when(orderRepository.getProductConsumptionReport(OrderStatus.ENTREGADO, from, to))
                .thenReturn(mockList);

        List<ProductConsumptionDTO> result = statisticsService.getTopProducts(0, from, to);

        // n se ajusta a 5, pero la lista tiene 3 → devuelve los 3
        assertThat(result).hasSize(3);
    }

    @Test
    void getPeriodsDemand_withDayPeriod_usesDailyQueryDirectly() {
        List<PeriodDemandDTO> daily = List.of(
                new PeriodDemandDTO("2025-01-01", 10L)
        );

        when(orderRepository.getDemandByDay(OrderStatus.ENTREGADO, from, to))
                .thenReturn(daily);

        List<PeriodDemandDTO> result = statisticsService.getPeriodsDemand("day", from, to);

        assertThat(result).isEqualTo(daily);
        verify(orderRepository).getDemandByDay(OrderStatus.ENTREGADO, from, to);
        verify(orderRepository, never())
                .getDemandByHour(any(), any(), any());
    }

    @Test
    void getPeriodsDemand_withHourPeriod_convertsUtcHourToLocalLabel() {
        // periodo = "3" (3hs UTC) → en Buenos Aires (UTC-3) debería ser 00:00-01:00
        List<PeriodDemandDTO> byHour = List.of(
                new PeriodDemandDTO("3", 7L)
        );

        when(orderRepository.getDemandByHour(OrderStatus.ENTREGADO, from, to))
                .thenReturn(byHour);

        List<PeriodDemandDTO> result = statisticsService.getPeriodsDemand("hour", from, to);

        assertThat(result).hasSize(1);
        PeriodDemandDTO dto = result.get(0);
        assertThat(dto.getPedidos()).isEqualTo(7L);
        assertThat(dto.getPeriodo()).isEqualTo("00:00-01:00");
    }
}
