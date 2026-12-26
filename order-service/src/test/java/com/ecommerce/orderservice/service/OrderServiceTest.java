package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.client.ProductClient;
import com.ecommerce.orderservice.dto.PlaceOrderRequest;
import com.ecommerce.orderservice.dto.ProductResponse;
import com.ecommerce.orderservice.entity.ShoppingOrder;
import com.ecommerce.orderservice.exception.InsufficientStockException;
import com.ecommerce.orderservice.exception.ProductNotFoundException;
import com.ecommerce.orderservice.repository.OrderRepository;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductClient productClient;

    @InjectMocks
    private OrderService orderService;

    @Test
    void placeOrderCalculatesAmountAndSetsPendingStatus() {
        when(productClient.getProductById(12L))
                .thenReturn(new ProductResponse(12L, "Tea", new BigDecimal("4.25"), 8));
        when(orderRepository.save(any(ShoppingOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ShoppingOrder order = orderService.placeOrder(new PlaceOrderRequest(7L, 12L, 3));

        assertEquals(7L, order.getUserId());
        assertEquals(12L, order.getProductId());
        assertEquals(3, order.getQuantity());
        assertEquals(new BigDecimal("12.75"), order.getTotalAmount());
        assertEquals("PENDING", order.getStatus());
        verify(orderRepository).save(order);
    }

    @Test
    void placeOrderRejectsMissingProduct() {
        FeignException.NotFound notFound = mock(FeignException.NotFound.class);
        when(productClient.getProductById(12L)).thenThrow(notFound);

        assertThrows(ProductNotFoundException.class,
                () -> orderService.placeOrder(new PlaceOrderRequest(7L, 12L, 1)));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void placeOrderRejectsInsufficientStock() {
        when(productClient.getProductById(12L))
                .thenReturn(new ProductResponse(12L, "Tea", new BigDecimal("4.25"), 2));

        assertThrows(InsufficientStockException.class,
                () -> orderService.placeOrder(new PlaceOrderRequest(7L, 12L, 3)));
        verify(orderRepository, never()).save(any());
    }
}
