
package com.techtalks.docchase.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "requests")
@Getter
@Setter
public class ClientRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id")
    private Client client;

    private String title;

    private LocalDate dueDate;

    @Column(name = "required_documents", length = 2000)
    private String requiredDocuments;

    @Enumerated(EnumType.STRING)
    private RequestStatus status = RequestStatus.PENDING;

    private String magicTokenHash;

    private LocalDateTime tokenExpiresAt;

    private LocalDateTime lastReminderAt;
}
