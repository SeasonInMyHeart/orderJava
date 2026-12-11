package com.family.ordering.service;

import com.family.ordering.dto.response.FileUploadResponse;
import org.springframework.web.multipart.MultipartFile;

public interface FileUploadService {

    FileUploadResponse uploadImage(MultipartFile file);
}
