package ar.uba.fi.ingsoft1.product_example.menu;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatisticsService {

    private final OrderRepository orderRepository;
    private final MenuRepository menuRepository;

    public List<ProductConsumptionDTO> getProductConsumption(ZonedDateTime from, ZonedDateTime to) {
        return orderRepository.getProductConsumptionReport(OrderStatus.ENTREGADO, from, to);
    }

    public List<ProductConsumptionDTO> getTopProducts(int n, ZonedDateTime from, ZonedDateTime to) {
        List<ProductConsumptionDTO> all = getProductConsumption(from, to);
        if (n <= 0) n = 5;
        return all.stream().limit(n).collect(Collectors.toList());
    }

    public List<PeriodDemandDTO> getPeriodsDemand(String period, ZonedDateTime from, ZonedDateTime to) {
        
        if ("day".equalsIgnoreCase(period)) {
            return orderRepository.getDemandByDay(OrderStatus.ENTREGADO, from, to);
        
        }

        List<PeriodDemandDTO> byHour = orderRepository.getDemandByHour(OrderStatus.ENTREGADO, from, to);

        return byHour.stream().map(dto -> {
            int h = Integer.parseInt(dto.getPeriodo()); 
            String label = String.format("%02d:00-%02d:00", h, (h + 1) % 24);
            dto.setPeriodo(label);
            return dto;
        }).collect(Collectors.toList());
    }
}

