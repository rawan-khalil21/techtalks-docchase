package com.techtalks.docchase.repository;

import com.techtalks.docchase.model.FileItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FileItemRepository extends JpaRepository<FileItem, Long> {
    List<FileItem> findByClientId(Long clientId);
    List<FileItem> findByRequestId(Long requestId);
    Optional<FileItem> findByIdAndRequestId(Long id, Long requestId);
}
