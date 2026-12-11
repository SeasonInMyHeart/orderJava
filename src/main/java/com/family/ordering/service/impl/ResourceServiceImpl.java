package com.family.ordering.service.impl;

import com.family.ordering.common.exception.BusinessException;
import com.family.ordering.common.result.ResultCode;
import com.family.ordering.dto.response.ImageResourceResponse;
import com.family.ordering.service.ResourceService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ResourceServiceImpl implements ResourceService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");

    @Value("${app.upload.path:uploads}")
    private String uploadPath;

    @Override
    public List<ImageResourceResponse> listImages(String keyword) {
        Path imageDir = Path.of(uploadPath, "images").toAbsolutePath().normalize();
        if (!Files.exists(imageDir)) {
            return List.of();
        }

        try (var paths = Files.list(imageDir)) {
            String normalizedKeyword = keyword == null ? null : keyword.trim().toLowerCase(Locale.ROOT);
            return paths
                    .filter(Files::isRegularFile)
                    .filter(path -> hasAllowedExtension(path.getFileName().toString()))
                    .filter(path -> normalizedKeyword == null || normalizedKeyword.isBlank()
                            || path.getFileName().toString().toLowerCase(Locale.ROOT).contains(normalizedKeyword))
                    .sorted(Comparator.comparing(this::lastModifiedTime).reversed())
                    .map(this::toResponse)
                    .toList();
        } catch (IOException exception) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "读取图片资源失败");
        }
    }

    private ImageResourceResponse toResponse(Path path) {
        try {
            return ImageResourceResponse.builder()
                    .fileName(path.getFileName().toString())
                    .url("/uploads/images/" + path.getFileName())
                    .size(Files.size(path))
                    .updatedAt(lastModifiedTime(path))
                    .build();
        } catch (IOException exception) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "读取图片资源失败");
        }
    }

    private LocalDateTime lastModifiedTime(Path path) {
        try {
            return LocalDateTime.ofInstant(Files.getLastModifiedTime(path).toInstant(), ZoneId.systemDefault());
        } catch (IOException exception) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "读取图片资源失败");
        }
    }

    private boolean hasAllowedExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            return false;
        }
        String extension = fileName.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
        return ALLOWED_EXTENSIONS.contains(extension);
    }
}
