package com.sampati.SpringEcom.controller;

import com.sampati.SpringEcom.dto.AddToCartRequest;
import com.sampati.SpringEcom.dto.CartResponse;
import com.sampati.SpringEcom.dto.UpdateCartRequest;
import com.sampati.SpringEcom.model.User;
import com.sampati.SpringEcom.repo.UserRepository;
import com.sampati.SpringEcom.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final UserRepository userRepository;
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<CartResponse> addToCart(
            @AuthenticationPrincipal String email,
            @RequestBody AddToCartRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(cartService.addToCart(user, request));
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<CartResponse> getCart(@AuthenticationPrincipal String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(cartService.toResponse(cartService.getUserCart(user)));
    }

    @PutMapping("/{itemId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<CartResponse> updateQuantity(
            @AuthenticationPrincipal String email,
            @PathVariable Long itemId,
            @RequestBody UpdateCartRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(cartService.updateQuantity(user, itemId, request));
    }

    @DeleteMapping("/{itemId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<CartResponse> removeItem(
            @AuthenticationPrincipal String email,
            @PathVariable Long itemId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(cartService.removeItem(user, itemId));
    }

    @DeleteMapping("/clear")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> clearCart(@AuthenticationPrincipal String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        cartService.clearCart(user);
        return ResponseEntity.ok("Cart Cleared");
    }
}