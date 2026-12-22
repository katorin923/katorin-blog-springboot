package com.lwyatt.service;

import org.springframework.web.multipart.MultipartFile;

public interface ProjectImageStorageService {
    String storeProjectImage(MultipartFile imageFile, String currentImagePath);

    void deleteByWebPath(String webPath);
}
