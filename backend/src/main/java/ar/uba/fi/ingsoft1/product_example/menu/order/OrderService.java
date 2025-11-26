package ar.uba.fi.ingsoft1.product_example.menu.order;

import ar.uba.fi.ingsoft1.product_example.common.exception.OrderNotFound;
import ar.uba.fi.ingsoft1.product_example.common.exception.MenuNotFoundException;
import ar.uba.fi.ingsoft1.product_example.menu.stock.Stock;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.IngredientRepository;
import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.menu.order.enums.PaymentMethod;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.MenuCartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.ApplyPromotionResponseDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionService;
import ar.uba.fi.ingsoft1.product_example.user.EmailService;
import ar.uba.fi.ingsoft1.product_example.user.User;
import ar.uba.fi.ingsoft1.product_example.user.UserRepository;
import ar.uba.fi.ingsoft1.product_example.common.exception.ClientNotFound;

import java.util.List;
import java.util.Map;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final MenuRepository menuRepository;
    private final IngredientRepository ingredientRepository;
    private final PromotionService promotionService;
    private final EmailService emailService;
    private final UserRepository userRepository;


    private static final int PLUS_TIME_PER_MENU = 5; 

    public Order createOrder(Long clientId, Map<Long, Integer> menuQuantities, PaymentMethod paymentMethod, String userEmail) {

        long totalPrice = 0;
        int totalMenus = 0;
        int maxEstimatedTime = 0; 
        
        Map<Long, String> menuNames = new java.util.HashMap<>();

        for (Map.Entry<Long, Integer> entry : menuQuantities.entrySet()) {
            Menu menu = menuRepository.findById(entry.getKey())
                    .orElseThrow(() -> new MenuNotFoundException(entry.getKey()));
            totalPrice += menu.getPrice() * entry.getValue();
            int cantidad = entry.getValue();
            totalMenus += cantidad;

            menuNames.put(menu.getId(), menu.getName());

            if (menu.getEstimatedTime() != null && menu.getEstimatedTime() > maxEstimatedTime) {
                maxEstimatedTime = menu.getEstimatedTime();
            }
        }
        int tiempoTotalEstimado = maxEstimatedTime + (PLUS_TIME_PER_MENU * (totalMenus-1));

        ZonedDateTime createdAt = ZonedDateTime.now(ZoneId.of("America/Argentina/Buenos_Aires"));
        ZonedDateTime estimatedReadyTime = createdAt.plusMinutes(tiempoTotalEstimado);

    
        Long finalPrice = calculateFinalPrice(menuQuantities, userEmail);

        Order order = Order.builder()
            .clientId(clientId)
            .menuQuantities(menuQuantities)
            .menuNames(menuNames) // Guardamos los nombres en la orden
            .price(finalPrice)
            .status(OrderStatus.ORDEN_TOMADA)
            .timeOrdered(createdAt)
            .estimatedReadyTime(estimatedReadyTime)
            .paymentMethod(paymentMethod)
            .build();

        return orderRepository.save(order);
    }

    public Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFound(id));
    }

    public List<Order> getOrdersByClient(Long clientId) {
        return orderRepository.findByClientId(clientId);
    }

    public Order updateStatus(Long id, OrderStatus newStatus) {
        Order order = getOrder(id);
        if (newStatus == OrderStatus.PREPARANDO && order.getStatus() != OrderStatus.PREPARANDO) {
            java.util.Map<Long, Long> requiredPerIngredient = new java.util.HashMap<>();

            for (Map.Entry<Long, Integer> entry : order.getMenuQuantities().entrySet()) {
                Long menuId = entry.getKey();
                Integer quantityOrdered = entry.getValue();

                var menuOptional = menuRepository.findById(menuId);
                
                if (menuOptional.isEmpty()) {
                    order.setStatus(OrderStatus.CANCELADO);
                    return orderRepository.save(order);
                }

                Menu menu = menuOptional.get();

                for (Stock stockItem : menu.getStockItems()) {
                    Long ingredientId = stockItem.getIngredient().getId();
                    long totalToSubtract = stockItem.getQuantity() * quantityOrdered;
                    requiredPerIngredient.put(ingredientId,
                            requiredPerIngredient.getOrDefault(ingredientId, 0L) + totalToSubtract);
                }
            }

            boolean outOfStock = false;
            for (java.util.Map.Entry<Long, Long> req : requiredPerIngredient.entrySet()) {
                Long ingredientId = req.getKey();
                Long required = req.getValue();
                Ingredient ingredient = ingredientRepository.findById(ingredientId)
                        .orElseThrow(() -> new RuntimeException("Ingrediente no encontrado con id " + ingredientId));
                if (ingredient.getQuantity() < required) {
                    outOfStock = true;
                    break;
                }
            }

            if (outOfStock) {
                order.setStatus(OrderStatus.CANCELADO);
                return orderRepository.save(order);
            }

            for (java.util.Map.Entry<Long, Long> req : requiredPerIngredient.entrySet()) {
                Long ingredientId = req.getKey();
                Long required = req.getValue();
                Ingredient ingredient = ingredientRepository.findById(ingredientId).get();
                ingredient.setQuantity(ingredient.getQuantity() - required);
                ingredientRepository.save(ingredient);
            }

            User client = userRepository.findById(order.getClientId())
                .orElseThrow(() -> new ClientNotFound(order.getClientId()));

            List<Menu> menus = menuRepository.findAllById(order.getMenuQuantities().keySet());
            emailService.sendStatusOrderByMail(client.getUsername(), client.getName(), order, order.getMenuQuantities(), menus);
        }
        if (newStatus == OrderStatus.ENTREGADO) {
            order.setTimeDelivered(ZonedDateTime.now(ZoneId.of("America/Argentina/Buenos_Aires")));
        }
        if (newStatus == OrderStatus.PARA_RETIRAR) {
            User client = userRepository.findById(order.getClientId())
                .orElseThrow(() -> new ClientNotFound(order.getClientId()));

            List<Menu> menus = menuRepository.findAllById(order.getMenuQuantities().keySet());
            emailService.sendOrderByMail(client.getUsername(), client.getName(), order, order.getMenuQuantities(), menus);
        }
        order.setStatus(newStatus);
        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public void deleteOrder(Long id) {
        Order order = getOrder(id);
        if (order.getStatus() == OrderStatus.PREPARANDO || order.getStatus() == OrderStatus.PARA_RETIRAR) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede borrar un pedido en preparación o listo para retirar");
        }
        orderRepository.deleteById(id);
    }

    private Long calculateFinalPrice(Map<Long, Integer> menuQuantities, String userEmail) {
        long totalPrice = 0;
        java.util.List<MenuCartDTO> products = new java.util.ArrayList<>();
            for (Map.Entry<Long, Integer> entry : menuQuantities.entrySet()) {
                Menu menu = menuRepository.findById(entry.getKey())
                        .orElseThrow(() -> new MenuNotFoundException(entry.getKey()));
                totalPrice += menu.getPrice() * entry.getValue();
            products.add(MenuCartDTO.builder()
                .productId(menu.getId())
                .quantity(entry.getValue())
                .unitPrice(menu.getPrice().doubleValue())
                .build());
            }

        CartDTO cart = CartDTO.builder()
            .totalAmount((double) totalPrice)
            .products(products)
            .build();

        ApplyPromotionResponseDTO applyResponse = promotionService.applyPromotion(cart, userEmail);
        Double discount = applyResponse != null && applyResponse.getDiscountAmount() != null ? applyResponse.getDiscountAmount() : 0.0;

        double finalPriceDouble = (double) totalPrice - discount;
        if (finalPriceDouble < 0) finalPriceDouble = 0;
        long finalPrice = Math.round(finalPriceDouble);
        return finalPrice;
    }
}