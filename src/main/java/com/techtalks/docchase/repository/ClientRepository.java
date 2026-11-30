package com.techtalks.docchase.repository;

import com.techtalks.docchase.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {
}