
package com.techtalks.docchase.service;

import com.techtalks.docchase.model.ClientRequest;
import com.techtalks.docchase.model.FileItem;
import com.techtalks.docchase.repository.FileItemRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final long MAX_SIZE = 10L * 1024 * 1024;

    private final Path root;
    private final FileItemRepository fileRepository;

    public FileStorageService(@Value("${app.upload-dir}") String uploadDir,
                              FileItemRepository fileRepository) throws IOException {
        this.root = Path.of(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(root);
        this.fileRepository = fileRepository;
    }

    public FileItem store(ClientRequest request, MultipartFile file, String documentType) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("The file is empty");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new IllegalArgumentException("The file is larger than 10MB");
        }

        byte[] header = new byte[4];
        int read;
        try (InputStream in = file.getInputStream()) {
            read = in.readNBytes(header, 0, 4);
        }
        String type = read == 4 ? detectType(header) : null;
        if (type == null) {
            throw new IllegalArgumentException("Only PDF or JPG files are allowed");
        }

        String extension = type.equals("application/pdf") ? ".pdf" : ".jpg";
        String storedName = UUID.randomUUID() + extension;
        Path target = root.resolve(storedName).normalize();
        if (!target.startsWith(root)) {
            throw new IllegalArgumentException("Invalid file name");
        }
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }

        FileItem item = new FileItem();
        item.setRequest(request);
        item.setClient(request.getClient());
        item.setOriginalName(cleanName(file.getOriginalFilename()));
        item.setDocumentType(documentType);
        item.setStoredName(storedName);
        item.setContentType(type);
        item.setSizeBytes((int) file.getSize());
        return fileRepository.save(item);
    }

    public Resource load(FileItem item) {
        Path path = root.resolve(item.getStoredName()).normalize();
        if (!path.startsWith(root) || !Files.exists(path)) {
            throw new IllegalArgumentException("File not found");
        }
        return new FileSystemResource(path);
    }

    private String detectType(byte[] h) {
        if (h[0] == 0x25 && h[1] == 0x50 && h[2] == 0x44 && h[3] == 0x46) {
            return "application/pdf";
        }
        if ((h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        return null;
    }

    private String cleanName(String name) {
        if (name == null || name.isBlank()) {
            return "file";
        }
        String cleaned = Path.of(name.replace("\\", "/")).getFileName().toString();
        return cleaned.length() > 255 ? cleaned.substring(0, 255) : cleaned;
    }
}
