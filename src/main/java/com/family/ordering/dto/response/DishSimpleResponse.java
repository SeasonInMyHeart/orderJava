package com.family.ordering.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DishSimpleResponse {

    private Long id;

    private Long categoryId;

    private String categoryName;

    private String imageUrl;

    private String name;

    private String description;

    private String remark;

    private Integer rank;
}
