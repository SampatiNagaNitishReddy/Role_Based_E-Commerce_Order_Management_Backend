package com.sampati.SpringEcom.repo;

import com.sampati.SpringEcom.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {}

