package ar.uba.fi.ingsoft1.product_example.promotions;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.parameters.RequestBody;

@RestController
@RequestMapping("/promotions")
public class PromotionController {
    
    private final PromotionService promotionService;

    public PromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    @GetMapping
    @Operation(summary = "Get all promotions")
    public List<Promotion> getAllPromotions() {
        return promotionService.getAllPromotions();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a promotion by ID")
    public Promotion getPromotionById(@PathVariable Long id) {
        return promotionService.getPromotionById(id);
    }

    @PostMapping
    @Operation(summary = "Create a new promotion")
    public void createPromotion(@RequestBody PromotionCreateDTO promotionCreateDTO) {
        promotionService.createPromotion(promotionCreateDTO);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a promotion by ID")
    public void deletePromotion(@PathVariable Long id) {
        promotionService.deletePromotion(id);
    }

    @GetMapping("/active")
    @Operation(summary = "Get all active promotions")
    public List<Promotion> getActivePromotions() {
        return promotionService.getActivePromotions();
    }
}
