package com.sampati.SpringEcom.repo;

import com.sampati.SpringEcom.model.Order;
import com.sampati.SpringEcom.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser(User user);
    Optional<Order> findByStripeSessionId(String stripeSessionId);

    List<Order> findByUserOrderByCreatedAtDesc(User user);

    List<Order> findAllByOrderByCreatedAtDesc();

}
