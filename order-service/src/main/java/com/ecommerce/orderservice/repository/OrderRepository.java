package com.ecommerce.orderservice.repository;

import com.ecommerce.orderservice.entity.ShoppingOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<ShoppingOrder, Long> {
}
