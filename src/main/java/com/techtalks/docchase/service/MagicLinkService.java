package com.techtalks.docchase.service;

import com.techtalks.docchase.model.ClientRequest;
import com.techtalks.docchase.repository.ClientRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MagicLinkService {

    private static final int EXPIRY_DAYS = 7;

    private final ClientRequestRepository requestRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public String generateToken(Long requestId) {
        ClientRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));

        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        request.setMagicTokenHash(hash(rawToken));
        request.setTokenExpiresAt(LocalDateTime.now().plusDays(EXPIRY_DAYS));
        requestRepository.save(request);

        return rawToken;
    }

    public Optional<ClientRequest> validate(String rawToken) {
        return requestRepository.findByMagicTokenHash(hash(rawToken))
                .filter(r -> r.getTokenExpiresAt() != null
                        && r.getTokenExpiresAt().isAfter(LocalDateTime.now()));
    }

    private String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(
                    digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}