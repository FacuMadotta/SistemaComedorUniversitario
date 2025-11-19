package ar.uba.fi.ingsoft1.product_example.menu.statistics;

import ar.uba.fi.ingsoft1.product_example.menu.dtos.PeriodDemandDTO;
import ar.uba.fi.ingsoft1.product_example.menu.dtos.ProductConsumptionDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.time.ZonedDateTime;
import java.time.ZoneId;

@RestController
@RequestMapping("/stats")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/consumption")
    public ResponseEntity<List<ProductConsumptionDTO>> consumption(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        
        ZonedDateTime fromZ = from != null ? from.atStartOfDay(ZoneId.of("America/Argentina/Buenos_Aires")) : null;
        ZonedDateTime toZ = to != null ? to.plusDays(1).atStartOfDay(ZoneId.of("America/Argentina/Buenos_Aires")) : null;
        List<ProductConsumptionDTO> data = statisticsService.getProductConsumption(fromZ, toZ);
        return ResponseEntity.ok(data);
    }

    @GetMapping("/top-products")
    public ResponseEntity<List<ProductConsumptionDTO>> topProducts(
            @RequestParam(defaultValue = "5") int n,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        ZonedDateTime fromZ = from != null ? from.atStartOfDay(ZoneId.of("America/Argentina/Buenos_Aires")) : null;
        ZonedDateTime toZ = to != null ? to.plusDays(1).atStartOfDay(ZoneId.of("America/Argentina/Buenos_Aires")) : null;
        List<ProductConsumptionDTO> data = statisticsService.getTopProducts(n, fromZ, toZ);
        return ResponseEntity.ok(data);
    }

    @GetMapping("/periods")
    public ResponseEntity<List<PeriodDemandDTO>> periods(
            @RequestParam(defaultValue = "hour") String period,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        ZonedDateTime fromZ = from != null ? from.atStartOfDay(ZoneId.of("America/Argentina/Buenos_Aires")) : null;
        ZonedDateTime toZ = to != null ? to.plusDays(1).atStartOfDay(ZoneId.of("America/Argentina/Buenos_Aires")) : null;
        List<PeriodDemandDTO> data = statisticsService.getPeriodsDemand(period, fromZ, toZ);
        return ResponseEntity.ok(data);
    }
}
