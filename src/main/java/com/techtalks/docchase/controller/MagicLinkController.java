
package com.techtalks.docchase.controller;

import com.techtalks.docchase.model.ClientRequest;
import com.techtalks.docchase.repository.ClientRequestRepository;
import com.techtalks.docchase.service.EmailService;
import com.techtalks.docchase.service.MagicLinkService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
public class MagicLinkController {

    private final MagicLinkService magicLinkService;
    private final EmailService emailService;
    private final ClientRequestRepository requestRepository;

    @Value("${app.base-url:http://localhost:8081}")
    private String baseUrl;

    @PostMapping("/api/requests/{id}/magic-link")
    public Map<String, String> create(@PathVariable Long id) {

        ClientRequest request = requestRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Request not found"));

        String token = magicLinkService.generateToken(id);

        String link = baseUrl.replaceAll("/+$", "")
                + "/portal/" + token;

        String email = request.getClient().getEmail();

        String subject = "Document Request - DocChase";

        String body = """
                Hello %s,

                Your accountant has created a document request for you.

                Request: %s
                Due Date: %s

                Please use the following secure link to upload your documents:

                %s

                This link expires in 7 days.

                Best regards,
                DocChase Team
                """.formatted(
                request.getClient().getName(),
                request.getTitle(),
                request.getDueDate(),
                link
        );

        emailService.send(email, subject, body);

        return Map.of(
                "message", "Magic Link generated successfully",
                "link", link
        );
    }

    // Open the upload page after validating the token
    @GetMapping("/portal/{token}")
    public ResponseEntity<Void> open(@PathVariable String token) {

        Optional<ClientRequest> request =
                magicLinkService.validate(token);

        String destination;

        if (request.isEmpty()) {
            destination = "/client-upload.html?expired=1";
        } else {
            destination = "/client-upload.html?t=" + token;
        }

        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, destination)
                .build();
    }

    // Return request information to the upload page
    @GetMapping("/portal/{token}/details")
    public ResponseEntity<Map<String, Object>> getDetails(
            @PathVariable String token) {

        Optional<ClientRequest> request =
                magicLinkService.validate(token);

        if (request.isEmpty()) {
            return ResponseEntity.status(HttpStatus.GONE)
                    .body(Map.of(
                            "error",
                            "This link is invalid or has expired"
                    ));
        }

        ClientRequest r = request.get();

        Map<String, Object> details = new LinkedHashMap<>();

        details.put("title", r.getTitle());
        details.put("dueDate", r.getDueDate());
        details.put("clientName", r.getClient().getName());
        details.put("requiredDocuments", r.getRequiredDocuments());

        return ResponseEntity.ok(details);
    }
}
