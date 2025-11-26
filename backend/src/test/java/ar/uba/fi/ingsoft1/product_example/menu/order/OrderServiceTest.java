package ar.uba.fi.ingsoft1.product_example.menu.order;

import ar.uba.fi.ingsoft1.product_example.promotions.dtos.ApplyPromotionResponseDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionService;
import ar.uba.fi.ingsoft1.product_example.user.EmailService;
import ar.uba.fi.ingsoft1.product_example.user.UserRepository;
import ar.uba.fi.ingsoft1.product_example.user.User;
import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.IngredientRepository;
import ar.uba.fi.ingsoft1.product_example.menu.stock.Stock;
import ar.uba.fi.ingsoft1.product_example.menu.order.enums.PaymentMethod;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.ZoneId;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

public class OrderServiceTest {
    OrderService service;

    OrderRepository orderRepo = mock(OrderRepository.class);
    MenuRepository menuRepo = mock(MenuRepository.class);
    IngredientRepository ingredientRepo = mock(IngredientRepository.class);
    PromotionService promoService = mock(PromotionService.class);
    EmailService emailService = mock(EmailService.class);
    UserRepository userRepo = mock(UserRepository.class);

    @BeforeEach
    void setup() {
        service = new OrderService(
                orderRepo, menuRepo, ingredientRepo,
                promoService, emailService, userRepo
        );
    }

    @Test
    void createOrder_calculatesFinalPrice_andSaves() {
        Map<Long, Integer> quantities = Map.of(1L, 2);

        Menu menu = new Menu();
        menu.setId(1L);
        menu.setPrice(100L);
        menu.setEstimatedTime(10);

        when(menuRepo.findById(1L)).thenReturn(Optional.of(menu));

        ApplyPromotionResponseDTO resp = ApplyPromotionResponseDTO.builder()
        .discountAmount(50.0)
        .build();
        resp.setDiscountAmount(50.0);
        when(promoService.applyPromotion(any(), any())).thenReturn(resp);

        when(orderRepo.save(any())).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(99L);
            return o;
        });

        Order order = service.createOrder(3L, quantities, PaymentMethod.CARD, null);

        assertEquals(150L, order.getPrice());

        assertEquals(3L, order.getClientId());
        assertEquals(OrderStatus.ORDEN_TOMADA, order.getStatus());
        assertNotNull(order.getTimeOrdered());
        assertNotNull(order.getEstimatedReadyTime());

        assertEquals(
                ZoneId.of("America/Argentina/Buenos_Aires"),
                order.getTimeOrdered().getZone()
        );
    }

    @Test
    void updateStatus_toPreparing_withStock_updatesIngredients() {
        Order order = Order.builder()
                .id(1L)
                .clientId(10L)
                .status(OrderStatus.ORDEN_TOMADA)
                .menuQuantities(Map.of(1L, 2))
                .build();

        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));

        Ingredient ing = new Ingredient();
        ing.setId(5L);
        ing.setQuantity(100L);

        Stock st = new Stock();
        st.setIngredient(ing);
        st.setQuantity(10L);

        Menu menu = new Menu();
        menu.setId(1L);
        menu.setStockItems(java.util.List.of(st));

        when(menuRepo.findById(1L)).thenReturn(Optional.of(menu));
        when(ingredientRepo.findById(5L)).thenReturn(Optional.of(ing));
        when(userRepo.findById(10L)).thenReturn(Optional.of(new User()));
        when(menuRepo.findAllById(any())).thenReturn(java.util.List.of(menu));
        when(orderRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.updateStatus(1L, OrderStatus.PREPARANDO);

        verify(ingredientRepo).save(argThat(i -> i.getQuantity() == 80L));
    }

    @Test
    void updateStatus_toPreparing_withoutStock_setsCancelled() {
        Order order = Order.builder()
                .id(1L)
                .clientId(10L)
                .status(OrderStatus.ORDEN_TOMADA)
                .menuQuantities(Map.of(1L, 2))
                .build();

        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));

        Ingredient ing = new Ingredient();
        ing.setId(5L);
        ing.setQuantity(5L); 

        Stock st = new Stock();
        st.setIngredient(ing);
        st.setQuantity(10L);

        Menu menu = new Menu();
        menu.setId(1L);
        menu.setStockItems(java.util.List.of(st));

        when(menuRepo.findById(1L)).thenReturn(Optional.of(menu));
        when(ingredientRepo.findById(5L)).thenReturn(Optional.of(ing));
        when(orderRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Order updated = service.updateStatus(1L, OrderStatus.PREPARANDO);

        assertEquals(OrderStatus.CANCELADO, updated.getStatus());
        verify(ingredientRepo, never()).save(any());
        verify(emailService, never()).sendStatusOrderByMail(any(), any(), any(), any(), any());
    }
    @Test
    void updateStatus_toDelivered_setsTimeDelivered() {
        Order order = Order.builder()
                .id(1L)
                .clientId(10L)
                .status(OrderStatus.PREPARANDO)
                .menuQuantities(Map.of())
                .build();

        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Order updated = service.updateStatus(1L, OrderStatus.ENTREGADO);

        assertEquals(OrderStatus.ENTREGADO, updated.getStatus());
        assertNotNull(updated.getTimeDelivered());
    }


}
