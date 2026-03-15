package com.sampati.SpringEcom.controller;

import com.sampati.SpringEcom.dto.CheckoutResponse;
import com.sampati.SpringEcom.dto.CreateOrderRequest;
import com.sampati.SpringEcom.model.Order;
import com.sampati.SpringEcom.model.OrderStatus;
import com.sampati.SpringEcom.model.User;
import com.sampati.SpringEcom.service.OrderService;
import com.sampati.SpringEcom.repo.UserRepository;
import com.stripe.model.Event;

import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;

    @Value("${stripe.webhookSecret}")
    private String webhookSecret;


    // Create Stripe checkout session and return url
    @PostMapping("user/orders/checkout")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<CheckoutResponse> checkout(
            @AuthenticationPrincipal String email

    ) throws Exception {

        //System.out.println("CHECKOUT HIT");
        //System.out.println("Authenticated email: " + email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        //System.out.println("User found: " + user.getId());

        String successUrl = "http://localhost:5173/checkout-success"; // front-end page
        String cancelUrl = "http://localhost:5173/cart"; // back to cart

        CheckoutResponse resp = orderService.createCheckoutSessionForUser(user, successUrl, cancelUrl);
        return ResponseEntity.ok(resp);
    }

    // Called by front-end after being redirected from stripe success url (optional testing-only)
    @GetMapping("user/orders/success")
    public ResponseEntity<?> handleSuccess(@RequestParam("session_id") String sessionId) throws Exception {
        Order order = orderService.handleSuccessfulPaymentAndCreateOrder(sessionId);
        return ResponseEntity.ok(Map.of(
                "message", "Order created",
                "orderId", order.getId()
        ));
    }

    @PostMapping("/payment/webhook")
    public ResponseEntity<String> stripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {

        String endpointSecret = webhookSecret;  // inject using @Value

        Event event;
        try {
            event = Webhook.constructEvent(
                    payload, sigHeader, endpointSecret
            );
        } catch (Exception e) {
            return ResponseEntity.status(400).body("Invalid signature");
        }

        if ("checkout.session.completed".equals(event.getType())) {
            Session session = (Session) event.getData().getObject();
            String sessionId = session.getId();

            try {
                orderService.handleSuccessfulPaymentAndCreateOrder(sessionId);
            } catch (Exception ex) {
                ex.printStackTrace();
                return ResponseEntity.status(500).body("Order creation failed");
            }
        }

        return ResponseEntity.ok("success");
    }


    @GetMapping("user/orders")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getMyOrders(@AuthenticationPrincipal String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(orderService.getOrdersForUser(user));
    }

    @GetMapping("/admin/orders")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrdersAdmin());
    }

    @PutMapping("/admin/orders/{orderId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestBody(required = false) Map<String, String> body
    ) {

        // 🔍 Validate request body
        if (body == null || body.get("status") == null || body.get("status").trim().isEmpty()) {
            throw new RuntimeException("Status is required in request body");
        }

        String status = body.get("status").trim().toUpperCase();

        // 🔍 Validate enum value before hitting service
        try {
            OrderStatus.valueOf(status);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid order status value: " + status);
        }

        // 🔥 Update order
        Order updatedOrder = orderService.updateOrderStatus(orderId, status);

        return ResponseEntity.ok(Map.of(
                "message", "Order status updated successfully",
                "orderId", updatedOrder.getId(),
                "newStatus", updatedOrder.getStatus()
        ));
    }
}
