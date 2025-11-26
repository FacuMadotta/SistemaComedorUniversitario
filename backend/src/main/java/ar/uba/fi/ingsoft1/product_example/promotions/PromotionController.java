package ar.uba.fi.ingsoft1.product_example.promotions;

import java.util.List;

import ar.uba.fi.ingsoft1.product_example.config.security.JwtUserDetails;
import org.springframework.security.core.Authentication;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.ApplyPromotionResponseDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.PromotionCreateDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.PromotionUpdateDTO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/promotions")
public class PromotionController {
    
    private final PromotionService promotionService;

    public PromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    @GetMapping
    @Operation(summary = "Get all promotions")
    @ResponseStatus(org.springframework.http.HttpStatus.OK)
    public List<Promotion> getAllPromotions() {
        return promotionService.getAllPromotions();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a promotion by ID")
    @ResponseStatus(org.springframework.http.HttpStatus.OK)
    public PromotionCreateDTO getPromotionById(@PathVariable Long id) {
        return promotionService.getPromotionById(id);
    }

    @PostMapping
    @Operation(summary = "Create a new promotion")
    public ResponseEntity<Promotion> createPromotion(@RequestBody PromotionCreateDTO promotionCreateDTO) {
        Promotion created = promotionService.createPromotion(promotionCreateDTO);
        var location = UriComponentsBuilder.fromPath("/promotions/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a promotion by ID")
    @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    public void deletePromotion(@PathVariable Long id) {
        promotionService.deletePromotion(id);
    }

    @GetMapping("/active")
    @Operation(summary = "Get all active promotions")
    @ResponseStatus(org.springframework.http.HttpStatus.OK)
    public List<Promotion> getActivePromotions() {
        return promotionService.getActivePromotions();
    }

    @PostMapping("/apply")
    @Operation(summary = "Apply valid promotions to a purchase")
    public ResponseEntity<ApplyPromotionResponseDTO> applyPromotion(@RequestBody CartDTO cartDTO, Authentication authentication) {
        String email = null;

        if (authentication != null) {
            Object principal = authentication.getPrincipal();

            if (principal instanceof JwtUserDetails userDetails) {
                email = userDetails.username();
            }
        }
        ApplyPromotionResponseDTO response = promotionService.applyPromotion(cartDTO, email);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/involved-product-ids")
    @Operation(summary = "Get product IDs involved in active promotions")
    public ResponseEntity<java.util.List<Long>> getInvolvedProductIds() {
        java.util.List<Long> ids = promotionService.getProductIdsInActivePromotions();
        return ResponseEntity.ok(ids);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Edit a promotion by ID")
    public ResponseEntity<Promotion> editPromotion(@PathVariable Long id, @RequestBody PromotionUpdateDTO promotionUpdateDTO) {
        Promotion updated = promotionService.updatePromotion(id, promotionUpdateDTO);
        return ResponseEntity.ok(updated);
    }
}
