package com.sampati.SpringEcom.service;

import com.sampati.SpringEcom.dto.*;
import com.sampati.SpringEcom.model.*;
import com.sampati.SpringEcom.repo.*;
import com.stripe.model.checkout.Session;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final CartRepository cartRepository; // your existing cart repo
    private final CartItemRepository cartItemRepository;
    private final ProductRepo productRepo;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final StripeService stripeService;
    private final AddressRepository addressRepository;


    // Create Stripe session from current user's cart and return checkout url
    public CheckoutResponse createCheckoutSessionForUser(
            User user,
            String successUrl,
            String cancelUrl
    ) throws Exception {

        //System.out.println("===== CHECKOUT SERVICE START =====");
        //System.out.println("User ID: " + user.getId());
        //System.out.println("User Email: " + user.getEmail());

        // 1️⃣ Load cart
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        System.out.println("Cart found. Cart ID: " + cart.getId());
        System.out.println("Cart item count: " + cart.getItems().size());

        // 2️⃣ Validate cart
        if (cart.getItems().isEmpty()) {
            System.out.println("Cart is empty — stopping checkout.");
            throw new RuntimeException("Cart is empty");
        }

        // 3️⃣ Convert cart items → Stripe line items
        List<StripeService.LineItem> stripeItems = cart.getItems().stream()
                .map(ci -> {
                    System.out.println("---- Processing Cart Item ----");
                    System.out.println("Product Name: " + ci.getProduct().getName());
                    System.out.println("Quantity: " + ci.getQuantity());
                    System.out.println("Price: " + ci.getPrice());

                    if (ci.getPrice() == null) {
                        throw new RuntimeException("Product price is NULL for product: "
                                + ci.getProduct().getName());
                    }

                    Long unitAmount =
                            ci.getPrice()
                                    .multiply(BigDecimal.valueOf(100))
                                    .longValue();

                    System.out.println("Stripe unit amount (paise): " + unitAmount);

                    return new StripeService.LineItem(
                            ci.getProduct().getName(),
                            unitAmount,
                            ci.getQuantity()
                    );
                })
                .collect(Collectors.toList());

       // System.out.println("Stripe line items prepared: " + stripeItems.size());
       // System.out.println("Calling Stripe to create session...");

        // 4️⃣ Create Stripe session
        Session session = stripeService.createCheckoutSession(
                stripeItems,
                successUrl,
                cancelUrl,
                String.valueOf(user.getId())
        );

       // System.out.println("Stripe session created successfully!");
        //System.out.println("Session ID: " + session.getId());
        //System.out.println("Checkout URL: " + session.getUrl());
        //System.out.println("===== CHECKOUT SERVICE END =====");

        return new CheckoutResponse(session.getUrl(), session.getId());
    }

    // Called after payment success (either via webhook or via success endpoint)
    @Transactional
    public Order handleSuccessfulPaymentAndCreateOrder(String stripeSessionId) throws Exception {

        // 1️⃣ Retrieve session & ensure payment is PAID
        Session session = stripeService.retrieveSession(stripeSessionId);

        if (!"paid".equalsIgnoreCase(session.getPaymentStatus())) {
            throw new RuntimeException("Payment not completed");
        }

        // 2️⃣ Extract user id from client_reference_id
        String clientRef = session.getClientReferenceId();
        if (clientRef == null) {
            throw new RuntimeException("Cannot find user reference in the session");
        }

        Long userId = Long.parseLong(clientRef);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 3️⃣ Idempotent — return existing order if already created
        Optional<Order> existing = orderRepository.findByStripeSessionId(stripeSessionId);
        if (existing.isPresent()) return existing.get();

        // 4️⃣ Load user's cart
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        // 5️⃣ Compute total
        BigDecimal totalAmount = cart.getItems().stream()
                .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 6️⃣ Fetch DEFAULT address (must exist)
        Address defaultAddress = addressRepository.findByUserAndIsDefaultTrue(user)
                .orElseThrow(() ->
                        new RuntimeException("No default address found. Please set a default address before placing order")
                );

        // 7️⃣ Create order + ADDRESS SNAPSHOT (important)
        Order order = Order.builder()
                .status(OrderStatus.PAID)
                .totalAmount(totalAmount)
                .stripeSessionId(stripeSessionId)
                .user(user)

                .shippingHouseNo(defaultAddress.getHouseNo())
                .shippingStreet(defaultAddress.getStreet())
                .shippingCity(defaultAddress.getCity())
                .shippingState(defaultAddress.getState())
                .shippingCountry(defaultAddress.getCountry())
                .shippingPostalCode(defaultAddress.getPostalCode())

                .build();

        // 8️⃣ Convert cart items → order items
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem ci : cart.getItems()) {
            OrderItem oi = OrderItem.builder()
                    .productId((long) ci.getProduct().getId())
                    .productName(ci.getProduct().getName())
                    .price(ci.getPrice())
                    .quantity(ci.getQuantity())
                    .productImageUrl(ci.getProduct().getImageUrl())
                    .order(order)
                    .build();

            orderItems.add(oi);
        }
        order.setItems(orderItems);

        // 9️⃣ Save order
        Order saved = orderRepository.save(order);

        // 🔟 Clear cart
        cartItemRepository.deleteAll(cart.getItems());
        cart.getItems().clear();
        cartRepository.save(cart);

        return saved;
    }



    public List<OrderResponseDTO> getOrdersForUser(User user) {

        List<Order> orders =
                orderRepository.findByUserOrderByCreatedAtDesc(user);

        return orders.stream()
                .map(this::mapToOrderResponse)
                .toList();
    }


    public List<AdminOrderResponseDto> getAllOrdersAdmin() {

        List<Order> orders =
                orderRepository.findAllByOrderByCreatedAtDesc();

        return orders.stream()
                .map(order -> AdminOrderResponseDto.builder()
                        .orderId(order.getId())
                        .userId(order.getUser().getId().toString())
                        .userName(order.getUser().getName())
                        .userEmail(order.getUser().getEmail())
                        .userPhone(order.getUser().getPhone())
                        .order(mapToOrderResponse(order))   // 🔁 reuse same mapper
                        .build()
                )
                .toList();
    }


    private OrderResponseDTO mapToOrderResponse(Order order) {

        List<OrderItemResponseDTO> itemDTOs = order.getItems().stream()
                .map(i -> OrderItemResponseDTO.builder()
                        .productId(i.getProductId())
                        .productName(i.getProductName())
                        .price(i.getPrice())
                        .quantity(i.getQuantity())
                        .productImageUrl(i.getProductImageUrl())
                        .build()
                ).toList();

        return OrderResponseDTO.builder()
                .orderId(order.getId())
                .totalAmount(order.getTotalAmount())
                .createdAt(order.getCreatedAt())
                .status(order.getStatus().name())

                .houseNo(order.getShippingHouseNo())
                .street(order.getShippingStreet())
                .city(order.getShippingCity())
                .state(order.getShippingState())
                .country(order.getShippingCountry())
                .postalCode(order.getShippingPostalCode())

                .items(itemDTOs)
                .build();
    }

    public Order updateOrderStatus(Long orderId, String status) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        try {
            OrderStatus newStatus = OrderStatus.valueOf(status.trim().toUpperCase());
            order.setStatus(newStatus);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid order status");
        }

        return orderRepository.save(order);
    }
}
