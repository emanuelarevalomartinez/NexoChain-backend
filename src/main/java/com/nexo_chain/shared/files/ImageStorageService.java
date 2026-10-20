package com.nexo_chain.shared.files;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface ImageStorageService {
    String storeImage(MultipartFile file, ImageFolder folder);
    Resource loadImage(String fileName, ImageFolder folder);
    void deleteImage(String fileName, ImageFolder folder);
}
