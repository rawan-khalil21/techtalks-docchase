
package com.techtalks.docchase.controller;

import com.techtalks.docchase.model.ClientRequest;
import com.techtalks.docchase.model.FileItem;
import com.techtalks.docchase.model.FileStatus;
import com.techtalks.docchase.model.RequestStatus;
import com.techtalks.docchase.repository.ClientRequestRepository;
import com.techtalks.docchase.repository.FileItemRepository;
import com.techtalks.docchase.service.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/review")
public class ReviewController {

    private final FileItemRepository fileItemRepository;
    private final ClientRequestRepository clientRequestRepository;
    private final FileStorageService fileStorageService;

    public ReviewController(FileItemRepository fileItemRepository,
                            ClientRequestRepository clientRequestRepository,
                            FileStorageService fileStorageService) {
        this.fileItemRepository = fileItemRepository;
        this.clientRequestRepository = clientRequestRepository;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping
    public String reviewAllDocuments(Model model) {
        List<FileItem> files = fileItemRepository.findAll();
        model.addAttribute("files", files);
        model.addAttribute("request", files.isEmpty() ? null : files.get(0).getRequest());
        return "document-review";
    }

    @GetMapping("/request/{requestId}")
    public String reviewRequestDocuments(@PathVariable Long requestId, Model model) {
        ClientRequest request = clientRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid request ID: " + requestId));

        List<FileItem> files = fileItemRepository.findByRequestId(requestId);
        model.addAttribute("request", request);
        model.addAttribute("files", files);

        return "document-review";
    }

    // Display the original PDF or JPG file in the browser
    @GetMapping("/files/{fileId}/preview")
    @ResponseBody
    public ResponseEntity<Resource> previewDocument(@PathVariable Long fileId) {

        Optional<FileItem> optionalFile = fileItemRepository.findById(fileId);

        if (optionalFile.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        FileItem file = optionalFile.get();

        try {
            Resource resource = fileStorageService.load(file);

            MediaType mediaType = MediaType.parseMediaType(file.getContentType());

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            ContentDisposition.inline()
                                    .filename(file.getOriginalName())
                                    .build()
                                    .toString()
                    )
                    .header("X-Content-Type-Options", "nosniff")
                    .body(resource);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/files/{fileId}/accept")
    public String acceptDocument(@PathVariable Long fileId,
                                 @RequestParam(required = false) Long requestId) {

        FileItem file = fileItemRepository.findById(fileId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid file ID: " + fileId));

        file.setStatus(FileStatus.ACCEPTED);
        file.setReviewNote(null);
        fileItemRepository.save(file);

        updateRequestStatus(file.getRequest());

        return buildRedirectUrl(requestId);
    }

    @PostMapping("/files/{fileId}/reject")
    public String rejectDocument(@PathVariable Long fileId,
                                 @RequestParam String reason,
                                 @RequestParam(required = false) Long requestId) {

        FileItem file = fileItemRepository.findById(fileId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid file ID: " + fileId));

        file.setStatus(FileStatus.REJECTED);
        file.setReviewNote(reason);
        fileItemRepository.save(file);

        updateRequestStatus(file.getRequest());

        return buildRedirectUrl(requestId);
    }

    @PostMapping("/files/{fileId}/resubmit")
    public String requestResubmit(@PathVariable Long fileId,
                                  @RequestParam String reason,
                                  @RequestParam(required = false) Long requestId) {

        FileItem file = fileItemRepository.findById(fileId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid file ID: " + fileId));

        file.setStatus(FileStatus.RESUBMIT_REQUESTED);
        file.setReviewNote(reason);
        fileItemRepository.save(file);

        updateRequestStatus(file.getRequest());

        return buildRedirectUrl(requestId);
    }

    private void updateRequestStatus(ClientRequest request) {
        if (request == null) return;

        List<FileItem> requestFiles =
                fileItemRepository.findByRequestId(request.getId());

        if (requestFiles.isEmpty()) return;

        boolean allAccepted = requestFiles.stream()
                .allMatch(f -> f.getStatus() == FileStatus.ACCEPTED);

        boolean anyAccepted = requestFiles.stream()
                .anyMatch(f -> f.getStatus() == FileStatus.ACCEPTED);

        if (allAccepted) {
            request.setStatus(RequestStatus.COMPLETE);
        } else if (anyAccepted) {
            request.setStatus(RequestStatus.PARTIAL);
        } else {
            request.setStatus(RequestStatus.PENDING);
        }

        clientRequestRepository.save(request);
    }

    private String buildRedirectUrl(Long requestId) {
        if (requestId != null) {
            return "redirect:/review/request/" + requestId;
        }

        return "redirect:/review";
    }
}
