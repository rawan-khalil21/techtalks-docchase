package com.techtalks.docchase.controller;

import com.techtalks.docchase.model.ClientRequest;
import com.techtalks.docchase.model.FileItem;
import com.techtalks.docchase.repository.FileItemRepository;
import com.techtalks.docchase.service.FileStorageService;
import com.techtalks.docchase.service.MagicLinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/portal/{token}/files")
@RequiredArgsConstructor
public class PortalFileController {

    private final MagicLinkService magicLinkService;
    private final FileStorageService storageService;
    private final FileItemRepository fileRepository;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> upload(@PathVariable String token,
                                    @RequestParam("file") MultipartFile file,
                                    @RequestParam("documentType") String documentType) throws IOException {
        Optional<ClientRequest> request = magicLinkService.validate(token);
        if (request.isEmpty()) {
            return invalidLink();
        }
        try {
            FileItem saved = storageService.store(request.get(), file, documentType);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "id", saved.getId(),
                            "name", saved.getOriginalName(),
                            "documentType", saved.getDocumentType()
                    ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> list(@PathVariable String token) {
        Optional<ClientRequest> request = magicLinkService.validate(token);
        if (request.isEmpty()) {
            return invalidLink();
        }
        List<Map<String, Object>> files = fileRepository.findByRequestId(request.get().getId())
                .stream()
                .map(f -> Map.<String, Object>of(
                        "id", f.getId(),
                        "name", f.getOriginalName(),
                        "documentType", f.getDocumentType() == null ? "" : f.getDocumentType(),
                        "type", f.getContentType(),
                        "size", f.getSizeBytes()))
                .toList();
        return ResponseEntity.ok(files);
    }

    @GetMapping("/{fileId}")
    public ResponseEntity<?> download(@PathVariable String token, @PathVariable Long fileId) {
        Optional<ClientRequest> request = magicLinkService.validate(token);
        if (request.isEmpty()) {
            return invalidLink();
        }
        Optional<FileItem> item = fileRepository.findByIdAndRequestId(fileId, request.get().getId());
        if (item.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "File not found"));
        }
        Resource resource = storageService.load(item.get());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(item.get().getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(item.get().getOriginalName()).build().toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(resource);
    }

    private ResponseEntity<?> invalidLink() {
        return ResponseEntity.status(HttpStatus.GONE)
                .body(Map.of("error", "This link is invalid or has expired"));
    }
}