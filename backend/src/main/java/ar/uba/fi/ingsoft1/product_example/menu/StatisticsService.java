package ar.uba.fi.ingsoft1.product_example.menu;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatisticsService {

    private final OrderRepository orderRepository;
    private final MenuRepository menuRepository;

    /**
     * Returns total quantity sold per menu (product) in given date range (inclusive).
     * If from/to are null, all orders are considered.
     */
    public List<ProductConsumptionDTO> getProductConsumption(LocalDate from, LocalDate to) {
        List<Order> orders = filterOrdersByDate(from, to);

        Map<Long, Long> totals = new HashMap<>();
        for (Order order : orders) {
            for (Map.Entry<Long, Integer> e : order.getMenuQuantities().entrySet()) {
                totals.put(e.getKey(), totals.getOrDefault(e.getKey(), 0L) + e.getValue());
            }
        }

        List<ProductConsumptionDTO> result = new ArrayList<>();
        for (Map.Entry<Long, Long> e : totals.entrySet()) {
            Long menuId = e.getKey();
            Long qty = e.getValue();
            String name = menuRepository.findById(menuId).map(Menu::getName).orElse("<Desconocido>");
            result.add(new ProductConsumptionDTO(name, qty));
        }

        result.sort(Comparator.comparingLong(ProductConsumptionDTO::getCantidad_vendida).reversed());
        return result;
    }

    public List<ProductConsumptionDTO> getTopProducts(int n, LocalDate from, LocalDate to) {
        List<ProductConsumptionDTO> all = getProductConsumption(from, to);
        if (n <= 0) n = 5;
        return all.stream().limit(n).collect(Collectors.toList());
    }

    /**
     * Group orders by hour or by day. period = "hour" | "day"
     */
    public List<PeriodDemandDTO> getPeriodsDemand(String period, LocalDate from, LocalDate to) {
        List<Order> orders = filterOrdersByDate(from, to);
        List<PeriodDemandDTO> result = new ArrayList<>();

        if ("day".equalsIgnoreCase(period)) {
            Map<LocalDate, Long> byDay = orders.stream()
                    .collect(Collectors.groupingBy(o -> o.getDateOrdered(), Collectors.counting()));

            List<LocalDate> sorted = new ArrayList<>(byDay.keySet());
            Collections.sort(sorted);
            DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
            for (LocalDate d : sorted) {
                result.add(new PeriodDemandDTO(d.format(fmt), byDay.get(d)));
            }
            return result;
        }

        // default: hour
        Map<Integer, Long> byHour = orders.stream()
                .collect(Collectors.groupingBy(o -> o.getTimeOrdered().getHour(), Collectors.counting()));

        List<Integer> hours = new ArrayList<>(byHour.keySet());
        Collections.sort(hours);
        for (int h : hours) {
            String label = String.format("%02d:00-%02d:00", h, (h + 1) % 24);
            result.add(new PeriodDemandDTO(label, byHour.get(h)));
        }
        return result;
    }

    private List<Order> filterOrdersByDate(LocalDate from, LocalDate to) {
        List<Order> all = orderRepository.findAll();
        return all.stream().filter(o -> {
            LocalDate d = o.getDateOrdered();
            if (d == null) return false;
            if (o.getStatus() == null || o.getStatus() != OrderStatus.ENTREGADO) return false;
            if (from != null && d.isBefore(from)) return false;
            if (to != null && d.isAfter(to)) return false;
            return true;
        }).collect(Collectors.toList());
    }
}
