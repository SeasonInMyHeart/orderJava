package com.family.ordering.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DishNameImageUpdateRequest {

    @NotBlank(message = "菜品名称不能为空")
    private String name;

    private String imageUrl;
}
