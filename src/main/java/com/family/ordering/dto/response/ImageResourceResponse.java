package com.family.ordering.dto.response;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ImageResourceResponse {

    private String fileName;

    private String url;

    private Long size;

    private LocalDateTime updatedAt;
}
