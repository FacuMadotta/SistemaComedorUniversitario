package ar.uba.fi.ingsoft1.product_example.menu;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/stats")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/consumption")
    public ResponseEntity<List<ProductConsumptionDTO>> consumption(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        List<ProductConsumptionDTO> data = statisticsService.getProductConsumption(from, to);
        return ResponseEntity.ok(data);
    }

    @GetMapping("/top-products")
    public ResponseEntity<List<ProductConsumptionDTO>> topProducts(
            @RequestParam(defaultValue = "5") int n,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        List<ProductConsumptionDTO> data = statisticsService.getTopProducts(n, from, to);
        return ResponseEntity.ok(data);
    }

    @GetMapping("/periods")
    public ResponseEntity<List<PeriodDemandDTO>> periods(
            @RequestParam(defaultValue = "hour") String period,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        List<PeriodDemandDTO> data = statisticsService.getPeriodsDemand(period, from, to);
        return ResponseEntity.ok(data);
    }
}
