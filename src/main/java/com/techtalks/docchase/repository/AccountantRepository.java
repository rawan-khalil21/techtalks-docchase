
package com.techtalks.docchase.repository;

import com.techtalks.docchase.model.Accountant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountantRepository extends JpaRepository<Accountant, Long> {

    Optional<Accountant> findByEmail(String email);
}
