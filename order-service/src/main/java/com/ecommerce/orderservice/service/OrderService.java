package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.client.ProductClient;
import com.ecommerce.orderservice.dto.PlaceOrderRequest;
import com.ecommerce.orderservice.dto.ProductResponse;
import com.ecommerce.orderservice.entity.ShoppingOrder;
import com.ecommerce.orderservice.exception.InsufficientStockException;
import com.ecommerce.orderservice.exception.OrderNotFoundException;
import com.ecommerce.orderservice.exception.ProductNotFoundException;
import com.ecommerce.orderservice.exception.ProductServiceUnavailableException;
import com.ecommerce.orderservice.exception.ProductUnavailableException;
import com.ecommerce.orderservice.repository.OrderRepository;
import feign.FeignException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;

    public OrderService(OrderRepository orderRepository, ProductClient productClient) {
        this.orderRepository = orderRepository;
        this.productClient = productClient;
    }

    public ShoppingOrder placeOrder(PlaceOrderRequest request) {
        ProductResponse product;
        try {
            product = productClient.getProductById(request.productId());
        } catch (FeignException.NotFound exception) {
            throw new ProductNotFoundException(request.productId());
        } catch (FeignException exception) {
            throw new ProductServiceUnavailableException(request.productId(), exception);
        }

        if (product == null || product.quantity() == null || product.price() == null
                || product.price().signum() <= 0) {
            throw new ProductServiceUnavailableException(request.productId());
        }
        if (product.quantity() <= 0) {
            throw new ProductUnavailableException(request.productId());
        }
        if (request.quantity() > product.quantity()) {
            throw new InsufficientStockException(request.productId(), product.quantity());
        }

        ShoppingOrder order = new ShoppingOrder();
        order.setUserId(request.userId());
        order.setProductId(request.productId());
        order.setQuantity(request.quantity());
        order.setTotalAmount(product.price().multiply(BigDecimal.valueOf(request.quantity())));
        order.setStatus("PENDING");
        return orderRepository.save(order);
    }

    public List<ShoppingOrder> getAllOrders() {
        return orderRepository.findAll();
    }

    public ShoppingOrder getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    public ShoppingOrder updateOrderStatus(Long id, String status) {
        ShoppingOrder order = getOrderById(id);
        order.setStatus(status);
        return orderRepository.save(order);
    }
}
