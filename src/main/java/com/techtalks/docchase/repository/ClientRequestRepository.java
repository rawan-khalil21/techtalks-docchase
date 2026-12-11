
package com.techtalks.docchase.repository;

import com.techtalks.docchase.model.ClientRequest;
import com.techtalks.docchase.model.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClientRequestRepository extends JpaRepository<ClientRequest, Long> {

    Optional<ClientRequest> findByMagicTokenHash(String hash);

    @Query("select r from ClientRequest r join fetch r.client where r.status <> :status")
    List<ClientRequest> findOpenWithClient(@Param("status") RequestStatus status);

    List<ClientRequest> findByClient_IdOrderByDueDateAsc(Long clientId);
}
