package com.footlivetrack.demo.service;

import com.footlivetrack.demo.service.impl.FileServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.multipart.MultipartFile;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class FileServiceImplTest {
    private FileServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new FileServiceImpl();
    }

    @Test
    void saveFileReturnsPath() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("test.txt");
        when(file.getInputStream()).thenReturn(new ByteArrayInputStream("test".getBytes()));
        when(file.isEmpty()).thenReturn(false);
        String result = service.saveFile(file, 1L, "identity");
        assertNotNull(result);
    }
} 