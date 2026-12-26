package com.ecommerce.orderservice.controller;

import com.ecommerce.orderservice.entity.ShoppingOrder;
import com.ecommerce.orderservice.exception.InsufficientStockException;
import com.ecommerce.orderservice.exception.OrderNotFoundException;
import com.ecommerce.orderservice.exception.ProductNotFoundException;
import com.ecommerce.orderservice.exception.ProductServiceUnavailableException;
import com.ecommerce.orderservice.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Test
    void placeOrderReturnsCreated() throws Exception {
        ShoppingOrder order = new ShoppingOrder();
        order.setUserId(5L);
        order.setProductId(9L);
        order.setQuantity(2);
        order.setTotalAmount(new BigDecimal("10.00"));
        order.setStatus("PENDING");
        when(orderService.placeOrder(any())).thenReturn(order);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":5,\"productId\":9,\"quantity\":2,\"totalAmount\":0,\"status\":\"CLIENT_VALUE\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void placeOrderRejectsNonPositiveQuantity() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":5,\"productId\":9,\"quantity\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void missingProductReturnsNotFound() throws Exception {
        when(orderService.placeOrder(any())).thenThrow(new ProductNotFoundException(9L));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":5,\"productId\":9,\"quantity\":1}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void insufficientStockReturnsConflict() throws Exception {
        when(orderService.placeOrder(any())).thenThrow(new InsufficientStockException(9L, 0));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":5,\"productId\":9,\"quantity\":1}"))
                .andExpect(status().isConflict());
    }

    @Test
    void productServiceFailureReturnsServiceUnavailable() throws Exception {
        when(orderService.placeOrder(any())).thenThrow(new ProductServiceUnavailableException(9L));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":5,\"productId\":9,\"quantity\":1}"))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void getMissingOrderReturnsNotFound() throws Exception {
        when(orderService.getOrderById(9L)).thenThrow(new OrderNotFoundException(9L));

        mockMvc.perform(get("/api/orders/9")).andExpect(status().isNotFound());
    }

    @Test
    void updateOrderStatusReturnsOk() throws Exception {
        ShoppingOrder order = new ShoppingOrder();
        order.setStatus("SHIPPED");
        when(orderService.updateOrderStatus(9L, "SHIPPED")).thenReturn(order);

        mockMvc.perform(put("/api/orders/9/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"SHIPPED\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void updateOrderStatusRejectsBlankStatus() throws Exception {
        mockMvc.perform(put("/api/orders/9/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }
}
