package com.techtalks.docchase.repository;

import com.techtalks.docchase.model.ClientRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ClientRequestRepository extends JpaRepository<ClientRequest, Long> {
    Optional<ClientRequest> findByMagicTokenHash(String hash);
}