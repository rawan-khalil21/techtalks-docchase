
package com.techtalks.docchase.repository;

import com.techtalks.docchase.model.RequestTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RequestTemplateRepository
        extends JpaRepository<RequestTemplate, Long> {
}
