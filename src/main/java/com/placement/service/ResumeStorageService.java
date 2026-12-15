package com.placement.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

@Service
public class ResumeStorageService {

    private final Path storageLocation;

    public ResumeStorageService(
            @Value("${app.upload.dir:uploads/resumes}") String uploadDir) {

        this.storageLocation = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();
    }

    public String store(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a PDF resume.");
        }

        if (file.getSize() > 5L * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Resume must not exceed 5 MB."
            );
        }

        String originalName = StringUtils.cleanPath(
                file.getOriginalFilename() == null
                        ? "resume.pdf"
                        : file.getOriginalFilename()
        );

        if (originalName.contains("..")
                || !originalName.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new IllegalArgumentException(
                    "Only PDF resume files are allowed."
            );
        }

        try {
            // Check the PDF signature rather than trusting the file extension.
            try (InputStream input = file.getInputStream()) {
                byte[] signature = input.readNBytes(5);

                if (!"%PDF-".equals(
                        new String(signature, StandardCharsets.US_ASCII))) {
                    throw new IllegalArgumentException(
                            "The uploaded file is not a valid PDF."
                    );
                }
            }

            Files.createDirectories(storageLocation);

            String storedName = UUID.randomUUID() + ".pdf";

            Path destination = storageLocation
                    .resolve(storedName)
                    .normalize();

            if (!destination.startsWith(storageLocation)) {
                throw new IllegalArgumentException("Invalid file path.");
            }

            Files.copy(
                    file.getInputStream(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            return storedName;

        } catch (IOException exception) {
            throw new IllegalArgumentException(
                    "Unable to save the resume. Please try again."
            );
        }
    }

    public Resource load(String storedName) {

        if (storedName == null
                || !storedName.matches(
                    "[a-fA-F0-9-]{36}\\.pdf"
                )) {
            throw new IllegalArgumentException("Invalid resume filename.");
        }

        try {
            Path file = storageLocation.resolve(storedName).normalize();

            if (!file.startsWith(storageLocation)) {
                throw new IllegalArgumentException("Invalid file path.");
            }

            Resource resource = new UrlResource(file.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            }

        } catch (IOException exception) {
            throw new IllegalArgumentException("Resume file not found.");
        }

        throw new IllegalArgumentException("Resume file not found.");
    }

    public void delete(String storedName) {

        if (storedName == null
                || !storedName.matches("[a-fA-F0-9-]{36}\\.pdf")) {
            return;
        }

        try {
            Path file = storageLocation.resolve(storedName).normalize();

            if (file.startsWith(storageLocation)) {
                Files.deleteIfExists(file);
            }
        } catch (IOException ignored) {
            // A failed cleanup does not invalidate the saved profile.
        }
    }
}