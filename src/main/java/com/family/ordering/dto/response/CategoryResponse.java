package com.family.ordering.dto.response;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CategoryResponse {

    private Long id;

    private String name;

    private Integer sortOrder;

    private Integer status;

    private Long dishCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
