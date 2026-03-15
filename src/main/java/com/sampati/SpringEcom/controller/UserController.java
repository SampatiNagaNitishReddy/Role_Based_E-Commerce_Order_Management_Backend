package com.sampati.SpringEcom.controller;

import com.sampati.SpringEcom.dto.UserSignupRequest;
import com.sampati.SpringEcom.model.User;
import com.sampati.SpringEcom.repo.UserRepository;
import com.sampati.SpringEcom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;

    @PostMapping("/signup")
    public ResponseEntity<String> register(@RequestBody UserSignupRequest request) {
        userService.registerUser(request);
        return ResponseEntity.ok("User registered successfully");
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication auth) {

        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "name", user.getName(),
                "email", user.getEmail(),
                "phone", user.getPhone(),
                "role", user.getRole().name()
        ));
    }

    @PutMapping("/update-phone")
    public ResponseEntity<?> updatePhone(
            Authentication auth,
            @RequestBody Map<String, String> body
    ) {
        String newPhone = body.get("phone");

        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPhone(newPhone);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of(
                "message", "Phone updated successfully",
                "phone", user.getPhone()
        ));
    }

    @PutMapping("/update-password")
    public ResponseEntity<?> updatePassword(
            Authentication auth,
            @RequestBody Map<String, String> body
    ) {
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");

        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!userService.passwordMatches(oldPassword, user.getPassword())) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Old password is incorrect"
            ));
        }

        user.setPassword(userService.encodePassword(newPassword));
        userRepository.save(user);

        return ResponseEntity.ok(Map.of(
                "message", "Password updated successfully"
        ));
    }

}
