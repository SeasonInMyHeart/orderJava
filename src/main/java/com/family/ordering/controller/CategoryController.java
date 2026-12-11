package com.family.ordering.controller;

import com.family.ordering.common.result.Result;
import com.family.ordering.dto.response.CategoryResponse;
import com.family.ordering.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "小程序分类接口")
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "查询可用菜品分类")
    @GetMapping
    public Result<List<CategoryResponse>> listEnabled() {
        return Result.success(categoryService.listEnabled());
    }
}
