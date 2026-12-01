package com.courseflow.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.courseflow.exception.BusinessRuleException;
import com.courseflow.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);

    private static final Map<String, Set<String>> ALLOWED_EXTENSIONS = Map.of(
            "covers", Set.of("jpg", "jpeg", "png", "webp", "gif"),
            "videos", Set.of("mp4", "webm", "mov", "m4v"),
            "pdfs", Set.of("pdf"),
            "assignments", Set.of("pdf", "doc", "docx", "txt", "zip", "png", "jpg", "jpeg")
    );

    private final Path uploadRoot;
    private final Cloudinary cloudinary;

    public FileStorageService(String uploadDir) {
        this(uploadDir, "", "", "");
    }

    @Autowired
    public FileStorageService(
            @Value("${app.upload.dir:uploads}") String uploadDir,
            @Value("${app.cloudinary.cloud-name:}") String cloudName,
            @Value("${app.cloudinary.api-key:}") String apiKey,
            @Value("${app.cloudinary.api-secret:}") String apiSecret) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        if (isNotBlank(cloudName) && isNotBlank(apiKey) && isNotBlank(apiSecret)) {
            this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                    "cloud_name", cloudName.trim(),
                    "api_key", apiKey.trim(),
                    "api_secret", apiSecret.trim(),
                    "secure", true
            ));
            log.info("Cloudinary storage enabled (cloud_name={})", cloudName.trim());
        } else {
            this.cloudinary = null;
            log.info("Cloudinary credentials not set; using local disk storage at {}", this.uploadRoot);
        }
    }

    public StoredFile store(MultipartFile file, String category) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleException("Please select a non-empty file to upload.");
        }
        Set<String> allowed = ALLOWED_EXTENSIONS.get(category);
        if (allowed == null) {
            throw new BusinessRuleException("Unsupported upload category: " + category);
        }

        String originalName = file.getOriginalFilename() == null
                ? "file"
                : Path.of(file.getOriginalFilename()).getFileName().toString();
        String ext = getExtension(originalName);
        if (!allowed.contains(ext)) {
            throw new BusinessRuleException("Invalid file type '." + ext + "' for " + category + ". Allowed: " + allowed);
        }

        String safeBase = originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
        String storedName = UUID.randomUUID() + "_" + safeBase;

        if (cloudinary != null) {
            return storeInCloudinary(file, category, storedName, originalName);
        }
        return storeLocally(file, category, storedName, originalName);
    }

    private StoredFile storeInCloudinary(MultipartFile file, String category, String storedName, String originalName) {
        String resourceType = switch (category) {
            case "covers" -> "image";
            case "videos" -> "video";
            default -> "raw";
        };
        String publicId = "raw".equals(resourceType) ? storedName : stripExtension(storedName);
        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "courseflow/" + category,
                            "resource_type", resourceType,
                            "public_id", publicId
                    )
            );
            Object secureUrlObj = result.get("secure_url");
            if (secureUrlObj == null) {
                throw new BusinessRuleException("Media upload failed: no URL returned from storage provider.");
            }
            String secureUrl = secureUrlObj.toString();
            return new StoredFile(secureUrl, originalName, secureUrl);
        } catch (IOException e) {
            log.error("Cloudinary upload failed for category={}: {}", category, e.getMessage());
            throw new BusinessRuleException("Failed to upload file to cloud storage. Please try again.");
        } catch (RuntimeException e) {
            if (e instanceof BusinessRuleException) {
                throw e;
            }
            log.error("Cloudinary upload error for category={}: {}", category, e.getMessage());
            throw new BusinessRuleException("Failed to upload file to cloud storage. Please try again.");
        }
    }

    private StoredFile storeLocally(MultipartFile file, String category, String storedName, String originalName) {
        try {
            Path categoryDir = uploadRoot.resolve(category).normalize();
            Files.createDirectories(categoryDir);
            Path target = categoryDir.resolve(storedName).normalize();
            if (!target.startsWith(categoryDir)) {
                throw new BusinessRuleException("Invalid file path.");
            }
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return new StoredFile(storedName, originalName, "/api/files/" + category + "/" + storedName);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file.", e);
        }
    }

    public Resource loadAsResource(String category, String filename) {
        if (!ALLOWED_EXTENSIONS.containsKey(category) || filename == null || filename.isBlank()) {
            throw new ResourceNotFoundException("File not found.");
        }
        if (filename.startsWith("https://") || filename.startsWith("http://")) {
            try {
                return new UrlResource(URI.create(filename));
            } catch (MalformedURLException e) {
                throw new ResourceNotFoundException("File not found.");
            }
        }
        try {
            Path categoryDir = uploadRoot.resolve(category).normalize();
            Path filePath = categoryDir.resolve(filename).normalize();
            if (!filePath.startsWith(categoryDir) || !Files.exists(filePath)) {
                throw new ResourceNotFoundException("File not found.");
            }
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("File not found.");
            }
            return resource;
        } catch (MalformedURLException e) {
            throw new ResourceNotFoundException("File not found.");
        }
    }

    private String getExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot + 1).toLowerCase();
    }

    private String stripExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot > 0 ? filename.substring(0, dot) : filename;
    }

    private boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public record StoredFile(String storedName, String originalName, String url) {}
}
