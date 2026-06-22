package com.habitproof.storage;

import org.springframework.web.multipart.MultipartFile;

public interface StorageService {
    /**
     * Uploads a file to the storage provider and returns the relative object key.
     */
    String uploadFile(MultipartFile file, String folder);

    /**
     * Generates a fully qualified URL for the given object key.
     */
    String getPublicUrl(String objectKey);
}
