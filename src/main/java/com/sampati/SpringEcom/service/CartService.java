package com.sampati.SpringEcom.service;

import com.sampati.SpringEcom.dto.AddToCartRequest;
import com.sampati.SpringEcom.dto.CartResponse;
import com.sampati.SpringEcom.dto.UpdateCartRequest;
import com.sampati.SpringEcom.model.Cart;
import com.sampati.SpringEcom.model.CartItem;
import com.sampati.SpringEcom.model.Product;
import com.sampati.SpringEcom.model.User;
import com.sampati.SpringEcom.repo.CartItemRepository;
import com.sampati.SpringEcom.repo.CartRepository;
import com.sampati.SpringEcom.repo.ProductRepo;
import com.sampati.SpringEcom.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepo productRepository;
    private final UserRepository userRepository;

    // Get or create a user's cart
    public Cart getUserCart(User user) {
        return cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setUser(user);
                    return cartRepository.save(cart);
                });
    }

    // Add item to cart
    public CartResponse addToCart(User user, AddToCartRequest request) {

        Cart cart = getUserCart(user);

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product Not Found"));

        // If the product already exists inside cart → increase quantity
        CartItem existing = cart.getItems().stream()
                .filter(i -> i.getProduct().getId() == product.getId())
                .findFirst()
                .orElse(null);

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + request.getQuantity());
            cartItemRepository.save(existing);
        } else {
            CartItem item = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .price(product.getPrice())
                    .quantity(request.getQuantity())
                    .build();

            cart.getItems().add(item);
            cartItemRepository.save(item);
        }

        return toResponse(cartRepository.save(cart));
    }

    // Update item quantity
    public CartResponse updateQuantity(User user, Long itemId, UpdateCartRequest request) {
        Cart cart = getUserCart(user);

        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        item.setQuantity(request.getQuantity());
        cartItemRepository.save(item);

        return toResponse(cart);
    }

    // Remove item from cart
    public CartResponse removeItem(User user, Long itemId) {
        Cart cart = getUserCart(user);

        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        cart.getItems().remove(item);
        cartItemRepository.delete(item);

        return toResponse(cartRepository.save(cart));
    }

    // Clear cart
    public void clearCart(User user) {
        Cart cart = getUserCart(user);
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    // Convert cart to response DTO
    public CartResponse toResponse(Cart cart) {

        List<CartResponse.Item> items = cart.getItems()
                .stream()
                .map(item -> new CartResponse.Item(
                        item.getId(),
                        item.getQuantity(),
                        item.getPrice(),
                        item.getProduct().getId(),        // int
                        item.getProduct().getName(),
                        item.getProduct().getImageUrl(),  // ✅ new
                        item.getProduct().getCategory()   // ✅ new
                ))
                .toList();

        BigDecimal total = items.stream()
                .map(i -> i.getPrice()
                        .multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(
                cart.getId(),
                total,
                items
        );
    }

}
