package ar.uba.fi.ingsoft1.product_example.menu.order;

import ar.uba.fi.ingsoft1.product_example.menu.order.enums.PaymentMethod;

import com.fasterxml.jackson.databind.ObjectMapper;

import ar.uba.fi.ingsoft1.product_example.menu.order.enums.PaymentMethod;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService; 

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllOrders_returnsList() throws Exception {
        List<Order> mockOrders = List.of(
                Order.builder().id(1L).clientId(10L).price(1500L).build(),
                Order.builder().id(2L).clientId(20L).price(2000L).build()
        );

        when(orderService.getAllOrders()).thenReturn(mockOrders);

        mockMvc.perform(get("/order"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].clientId").value(10));
    }

    @Test
    void getOrderById_returnsOrder() throws Exception {
        Order mockOrder = Order.builder()
                .id(5L)
                .clientId(99L)
                .price(3000L)
                .build();

        when(orderService.getOrder(5L)).thenReturn(mockOrder);

        mockMvc.perform(get("/order/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clientId").value(99));
    }

        @Test
        void createOrder_returnsSavedOrder() throws Exception {
        OrderRequest req = new OrderRequest();
        req.setClientId(10L);
        req.setMenuQuantities(Map.of(1L, 2));
        req.setPaymentMethod(PaymentMethod.CARD); 

        Order saved = Order.builder()
                .id(88L)
                .clientId(10L)
                .price(3000L)
                .menuQuantities(Map.of(1L, 2))
                .paymentMethod(PaymentMethod.CARD)
                .build();

        when(orderService.createOrder(
                eq(10L),
                any(),
                eq(PaymentMethod.CARD),
                isNull()   
        )).thenReturn(saved);

        mockMvc.perform(post("/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(88))
                .andExpect(jsonPath("$.price").value(3000));
        }


    @Test
    void updateStatus_returnsUpdatedOrder() throws Exception {
        Order updated = Order.builder()
                .id(50L)
                .clientId(20L)
                .status(OrderStatus.PREPARANDO)
                .build();

        when(orderService.updateStatus(eq(50L), eq(OrderStatus.PREPARANDO)))
                .thenReturn(updated);

        OrderStatusRequest statusReq = new OrderStatusRequest();
        statusReq.setStatus(OrderStatus.PREPARANDO);

        mockMvc.perform(put("/order/50/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(statusReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PREPARANDO"));
    }
}
