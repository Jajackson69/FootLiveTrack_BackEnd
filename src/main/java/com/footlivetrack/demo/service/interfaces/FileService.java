package com.footlivetrack.demo.service.interfaces;

import org.springframework.web.multipart.MultipartFile;


public interface FileService {
    String saveFile(MultipartFile file, Long userId, String documentType);
    String saveBase64File(String base64Content, String fileName, Long userId, String documentType);
    byte[] getFile(String filePath);
}
