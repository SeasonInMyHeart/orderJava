package com.family.ordering.service.impl;

import com.family.ordering.common.exception.BusinessException;
import com.family.ordering.common.result.ResultCode;
import com.family.ordering.dto.response.FileUploadResponse;
import com.family.ordering.service.FileUploadService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class FileUploadServiceImpl implements FileUploadService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");

    @Value("${app.upload.path:uploads}")
    private String uploadPath;

    @Override
    public FileUploadResponse uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "图片文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = getExtension(originalFilename);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "仅支持 jpg、jpeg、png、webp、gif 格式图片");
        }

        String fileName = UUID.randomUUID() + "." + extension;
        Path imageDir = Path.of(uploadPath, "images").toAbsolutePath().normalize();
        Path target = imageDir.resolve(fileName).normalize();
        if (!target.startsWith(imageDir)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "文件名不合法");
        }

        try {
            Files.createDirectories(imageDir);
            file.transferTo(target);
        } catch (IOException exception) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "图片上传失败");
        }

        return FileUploadResponse.builder()
                .fileName(fileName)
                .url("/uploads/images/" + fileName)
                .build();
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "图片文件必须包含扩展名");
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
