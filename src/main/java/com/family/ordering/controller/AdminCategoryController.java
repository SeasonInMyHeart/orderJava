package com.family.ordering.controller;

import com.family.ordering.common.result.Result;
import com.family.ordering.dto.request.CategorySaveRequest;
import com.family.ordering.dto.request.CategorySortRequest;
import com.family.ordering.dto.request.StatusUpdateRequest;
import com.family.ordering.dto.response.CategoryResponse;
import com.family.ordering.dto.response.PageResponse;
import com.family.ordering.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "后台分类管理")
@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminCategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "后台查询全部菜品分类")
    @GetMapping
    public Result<?> list(@RequestParam(required = false) Long pageNo,
                          @RequestParam(required = false) Long pageSize,
                          @RequestParam(required = false) String keyword) {
        if (pageNo != null || pageSize != null || keyword != null) {
            return Result.success(categoryService.pageForAdmin(pageNo, pageSize, keyword));
        }
        return Result.success(categoryService.listForAdmin());
    }

    @Operation(summary = "后台查询菜品分类详情")
    @GetMapping("/{id}")
    public Result<CategoryResponse> detail(@PathVariable Long id) {
        return Result.success(categoryService.getForAdmin(id));
    }

    @Operation(summary = "创建菜品分类")
    @PostMapping
    public Result<CategoryResponse> create(@Valid @RequestBody CategorySaveRequest request) {
        return Result.success(categoryService.create(request));
    }

    @Operation(summary = "更新菜品分类")
    @PutMapping("/{id}")
    public Result<CategoryResponse> update(@PathVariable Long id, @Valid @RequestBody CategorySaveRequest request) {
        return Result.success(categoryService.update(id, request));
    }

    @Operation(summary = "批量保存菜品分类顺序")
    @PatchMapping("/sort")
    public Result<Void> sort(@Valid @RequestBody CategorySortRequest request) {
        categoryService.sort(request.items());
        return Result.success(null);
    }

    @Operation(summary = "更新菜品分类启停状态")
    @PatchMapping("/{id}/status")
    public Result<CategoryResponse> updateStatus(@PathVariable Long id,
                                                 @Valid @RequestBody StatusUpdateRequest request) {
        return Result.success(categoryService.updateStatus(id, request.getStatus()));
    }

    @Operation(summary = "删除菜品分类")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.success(null);
    }
}
