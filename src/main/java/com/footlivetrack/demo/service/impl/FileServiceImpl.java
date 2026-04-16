package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.exception.FileStorageException;
import com.footlivetrack.demo.service.interfaces.FileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    @Value("${FILE_UPLOAD_DIR:uploads}")
    private String uploadDir;

    @Override
    public String saveFile(MultipartFile file, Long userId, String documentType) {
        try {
            // Create the directory if it doesn't exist
            String userDir = uploadDir + File.separator + userId + File.separator + documentType;
            Path uploadPath = Paths.get(userDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Generate a unique file name
            String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
            String fileExtension = getFileExtension(originalFilename);
            String uniqueFilename = UUID.randomUUID().toString() + fileExtension;

            // Save the file
            Path targetLocation = uploadPath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            return targetLocation.toString();
        } catch (IOException ex) {
            throw new FileStorageException("Could not store file. Please try again!", ex);
        }
    }

    @Override
    public String saveBase64File(String base64Content, String fileName, Long userId, String documentType) {
        try {
            // Check if the content is empty or null
            if (base64Content == null || base64Content.isEmpty()) {
                throw new FileStorageException("Base64 content cannot be empty");
            }
            
            // Create the directory if it doesn't exist
            String userDir = uploadDir + File.separator + userId + File.separator + documentType;
            Path uploadPath = Paths.get(userDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Remove the base64 prefix if present (e.g., "data:image/jpeg;base64,")
            String base64Data = base64Content;
            if (base64Content.contains(";base64,")) {
                base64Data = base64Content.split(";base64,")[1];
            } else if (base64Content.contains(",")) {
                base64Data = base64Content.split(",")[1];
            }
            
            // Clean the base64 string - remove any non-base64 characters
            base64Data = base64Data.replaceAll("[^A-Za-z0-9+/=]", "");
            
            // Ensure the string length is a multiple of 4 (add padding if needed)
            while (base64Data.length() % 4 != 0) {
                base64Data += "=";
            }

            // Generate a unique file name
            String fileExtension = getFileExtension(fileName);
            String uniqueFilename = UUID.randomUUID().toString() + fileExtension;

            // Decode and save the file
            byte[] decodedBytes;
            try {
                decodedBytes = Base64.getDecoder().decode(base64Data);
            } catch (IllegalArgumentException e) {
                throw new FileStorageException("Invalid base64 format: " + e.getMessage());
            }
            
            Path targetLocation = uploadPath.resolve(uniqueFilename);
            try (FileOutputStream fos = new FileOutputStream(targetLocation.toFile())) {
                fos.write(decodedBytes);
            }

            return targetLocation.toString();
        } catch (IOException ex) {
            throw new FileStorageException("Could not store file. Please try again!", ex);
        }
    }

    @Override
    public byte[] getFile(String filePath) {
        try {
            Path path = Paths.get(filePath);
            return Files.readAllBytes(path);
        } catch (IOException ex) {
            throw new FileStorageException("Could not read file. Please try again!", ex);
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) {
            return ".jpg"; // Default extension
        }
        return filename.substring(filename.lastIndexOf("."));
    }
}
