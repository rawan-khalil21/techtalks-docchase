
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

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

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

        List<ClientRequest> requests = clientRequestRepository.findAll()
                .stream()
                .filter(request ->
                        !fileItemRepository.findByRequestId(request.getId()).isEmpty())
                .toList();

        model.addAttribute("requests", requests);
        model.addAttribute("request", null);
        model.addAttribute("files", List.of());

        return "document-review";
    }

    @GetMapping("/request/{requestId}")
    public String reviewRequestDocuments(@PathVariable Long requestId, Model model) {

        ClientRequest request = clientRequestRepository.findById(requestId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid request ID: " + requestId));

        List<FileItem> files = fileItemRepository.findByRequestId(requestId);

        model.addAttribute("request", request);
        model.addAttribute("files", files);
        model.addAttribute("incompleteDocuments",
                findIncompleteDocuments(request, files));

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
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid file ID: " + fileId));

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
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid file ID: " + fileId));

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
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid file ID: " + fileId));

        file.setStatus(FileStatus.RESUBMIT_REQUESTED);
        file.setReviewNote(reason);
        fileItemRepository.save(file);

        updateRequestStatus(file.getRequest());

        return buildRedirectUrl(requestId);
    }

    private void updateRequestStatus(ClientRequest request) {

        if (request == null) {
            return;
        }

        List<FileItem> requestFiles =
                fileItemRepository.findByRequestId(request.getId());

        List<String> requiredDocuments =
                parseRequiredDocuments(request.getRequiredDocuments());

        Set<String> acceptedTypes = requestFiles.stream()
                .filter(file -> file.getStatus() == FileStatus.ACCEPTED)
                .map(FileItem::getDocumentType)
                .map(this::normalize)
                .filter(type -> !type.isEmpty())
                .collect(Collectors.toSet());

        boolean allRequiredAccepted = !requiredDocuments.isEmpty()
                && requiredDocuments.stream()
                .allMatch(document ->
                        acceptedTypes.contains(normalize(document)));

        boolean anyRequiredAccepted = requiredDocuments.stream()
                .anyMatch(document ->
                        acceptedTypes.contains(normalize(document)));

        if (allRequiredAccepted) {
            request.setStatus(RequestStatus.COMPLETE);
        } else if (anyRequiredAccepted) {
            request.setStatus(RequestStatus.PARTIAL);
        } else {
            request.setStatus(RequestStatus.PENDING);
        }

        clientRequestRepository.save(request);
    }

    private List<String> findIncompleteDocuments(ClientRequest request,
                                                  List<FileItem> files) {

        List<String> requiredDocuments =
                parseRequiredDocuments(request.getRequiredDocuments());

        Set<String> acceptedTypes = files.stream()
                .filter(file -> file.getStatus() == FileStatus.ACCEPTED)
                .map(FileItem::getDocumentType)
                .map(this::normalize)
                .filter(type -> !type.isEmpty())
                .collect(Collectors.toSet());

        return requiredDocuments.stream()
                .filter(document ->
                        !acceptedTypes.contains(normalize(document)))
                .toList();
    }

    private List<String> parseRequiredDocuments(String value) {

        if (value == null || value.isBlank()) {
            return List.of();
        }

        return Arrays.stream(value.split("[\\n,;|]+"))
                .map(String::trim)
                .filter(document -> !document.isEmpty())
                .distinct()
                .toList();
    }

    private String normalize(String value) {

        return value == null
                ? ""
                : value.trim().toLowerCase(Locale.ROOT);
    }

    private String buildRedirectUrl(Long requestId) {

        if (requestId != null) {
            return "redirect:/review/request/" + requestId;
        }

        return "redirect:/review";
    }
}
