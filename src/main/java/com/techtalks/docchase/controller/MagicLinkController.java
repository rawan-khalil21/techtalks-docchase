package com.techtalks.docchase.controller;

import com.techtalks.docchase.model.ClientRequest;
import com.techtalks.docchase.service.MagicLinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
public class MagicLinkController {

    private final MagicLinkService magicLinkService;

    @PostMapping("/api/requests/{id}/magic-link")
    public Map<String, String> create(@PathVariable Long id) {
        String token = magicLinkService.generateToken(id);
        return Map.of("link", "http://localhost:8080/portal/" + token);
    }

    @GetMapping("/portal/{token}")
    public ResponseEntity<Map<String, String>> open(@PathVariable String token) {
        Optional<ClientRequest> request = magicLinkService.validate(token);
        if (request.isEmpty()) {
            return ResponseEntity.status(HttpStatus.GONE)
                    .body(Map.of("error", "This link is invalid or has expired"));
        }
        ClientRequest r = request.get();
        return ResponseEntity.ok(Map.of(
                "title", r.getTitle(),
                "dueDate", r.getDueDate().toString()));
    }
}