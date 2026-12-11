package com.family.ordering.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DishSimpleSaveRequest {

    @NotNull(message = "菜品分类不能为空")
    private Long categoryId;

    @NotBlank(message = "菜品名称不能为空")
    private String name;

    private String remark;

    private String imageUrl;

    @Min(value = 0, message = "排名不能为负数")
    private Integer rank;
}
