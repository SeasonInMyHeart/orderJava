package com.family.ordering.controller;

import com.family.ordering.common.result.Result;
import com.family.ordering.dto.request.DishNameImageUpdateRequest;
import com.family.ordering.dto.request.DishSimpleSaveRequest;
import com.family.ordering.dto.request.StatusUpdateRequest;
import com.family.ordering.dto.response.DishSimpleResponse;
import com.family.ordering.dto.response.PageResponse;
import com.family.ordering.service.DishService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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

@Tag(name = "后台菜品管理")
@RestController
@RequestMapping("/api/admin/dishes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminDishController {

    private final DishService dishService;

    @Operation(summary = "后台分页查询菜品")
    @GetMapping
    public Result<PageResponse<DishSimpleResponse>> page(@RequestParam(defaultValue = "1") Long pageNo,
                                                         @RequestParam(defaultValue = "10") Long pageSize,
                                                         @RequestParam(required = false) String keyword,
                                                         @RequestParam(required = false) Long categoryId) {
        return Result.success(dishService.pageSimpleForAdmin(pageNo, pageSize, keyword, categoryId));
    }

    @Operation(summary = "后台查询菜品详情")
    @GetMapping("/{id}")
    public Result<DishSimpleResponse> detail(@PathVariable Long id) {
        return Result.success(dishService.getSimpleForAdmin(id));
    }

    @Operation(summary = "创建菜品")
    @PostMapping
    public Result<DishSimpleResponse> create(@Valid @RequestBody DishSimpleSaveRequest request) {
        return Result.success(dishService.createSimple(request));
    }

    @Operation(summary = "更新菜品")
    @PutMapping("/{id}")
    public Result<DishSimpleResponse> update(@PathVariable Long id, @Valid @RequestBody DishSimpleSaveRequest request) {
        return Result.success(dishService.updateSimple(id, request));
    }

    @Operation(summary = "更新菜品名称和图片")
    @PatchMapping("/{id}/name-image")
    public Result<DishSimpleResponse> updateNameAndImage(@PathVariable Long id,
                                                         @Valid @RequestBody DishNameImageUpdateRequest request) {
        dishService.updateNameAndImage(id, request);
        return Result.success(dishService.getSimpleForAdmin(id));
    }

    @Operation(summary = "更新菜品启停状态")
    @PatchMapping("/{id}/status")
    public Result<DishSimpleResponse> updateStatus(@PathVariable Long id,
                                                   @Valid @RequestBody StatusUpdateRequest request) {
        dishService.updateStatus(id, request.getStatus());
        return Result.success(dishService.getSimpleForAdmin(id));
    }

    @Operation(summary = "删除菜品")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        dishService.delete(id);
        return Result.success(null);
    }
}
