package com.family.ordering.dto.response;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MenuCategoryResponse {

    private Long id;

    private String name;

    private Integer sortOrder;

    private List<DishResponse> dishes;
}
