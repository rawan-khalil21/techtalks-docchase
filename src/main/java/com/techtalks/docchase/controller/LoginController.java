
package com.techtalks.docchase.controller;

import com.techtalks.docchase.model.Accountant;
import com.techtalks.docchase.repository.AccountantRepository;
import com.techtalks.docchase.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class LoginController {

    private final AuthService authService;
    private final AccountantRepository accountantRepository;

    public LoginController(
            AuthService authService,
            AccountantRepository accountantRepository) {
        this.authService = authService;
        this.accountantRepository = accountantRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(
            @RequestBody LoginRequest request,
            HttpSession session) {

        if (request == null || request.email() == null
                || request.password() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email and password are required"));
        }

        boolean authenticated = authService.login(
                request.email(),
                request.password()
        );

        if (!authenticated) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid email or password"));
        }

        Accountant accountant = accountantRepository
                .findByEmail(request.email().trim())
                .orElseThrow();

        session.setAttribute("accountantId", accountant.getId());

        return ResponseEntity.ok(
                Map.of("message", "Login successful")
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(
            HttpSession session) {

        session.invalidate();

        return ResponseEntity.ok(
                Map.of("message", "Logged out successfully")
        );
    }

    public record LoginRequest(String email, String password) {
    }
}
