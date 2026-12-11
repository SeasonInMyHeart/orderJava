package com.family.ordering.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DishSimpleSaveRequest {

    @NotNull(message = "菜品分类不能为空")
    private Long categoryId;

    @NotBlank(message = "菜品名称不能为空")
    private String name;

    @Size(max = 500, message = "做法最多 500 字")
    private String description;

    @Size(max = 255, message = "做菜备注最多 255 字")
    private String remark;

    private String imageUrl;

    @Min(value = 0, message = "排名不能为负数")
    private Integer rank;
}
