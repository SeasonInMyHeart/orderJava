package com.family.ordering.controller;

import com.family.ordering.common.result.Result;
import com.family.ordering.dto.request.DishNameImageUpdateRequest;
import com.family.ordering.dto.request.DishSaveRequest;
import com.family.ordering.dto.request.DishSimpleSaveRequest;
import com.family.ordering.dto.response.DishResponse;
import com.family.ordering.dto.response.DishSimpleResponse;
import com.family.ordering.dto.response.MenuCategoryResponse;
import com.family.ordering.service.DishService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "小程序菜品接口")
@RestController
@RequestMapping("/api/dishes")
@RequiredArgsConstructor
public class DishController {

    private final DishService dishService;

    @Operation(summary = "查询可点菜品")
    @GetMapping
    public Result<List<DishResponse>> listEnabled(@RequestParam(required = false) Long categoryId) {
        return Result.success(dishService.listEnabled(categoryId));
    }

    @Operation(summary = "查询小程序菜单")
    @GetMapping("/menu")
    public Result<List<MenuCategoryResponse>> listMenu() {
        return Result.success(dishService.listEnabledMenu());
    }

    @Operation(summary = "小程序新增菜品")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<DishResponse> create(@Valid @RequestBody DishSaveRequest request) {
        return Result.success(dishService.create(request));
    }

    @Operation(summary = "小程序简化新增菜品")
    @PostMapping("/simple")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<DishSimpleResponse> createSimple(@Valid @RequestBody DishSimpleSaveRequest request) {
        return Result.success(dishService.createSimple(request));
    }

    @Operation(summary = "小程序编辑菜品")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<DishResponse> update(@PathVariable Long id, @Valid @RequestBody DishSaveRequest request) {
        return Result.success(dishService.update(id, request));
    }

    @Operation(summary = "小程序简化编辑菜品")
    @PutMapping("/{id}/simple")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<DishSimpleResponse> updateSimple(@PathVariable Long id,
                                                   @Valid @RequestBody DishSimpleSaveRequest request) {
        return Result.success(dishService.updateSimple(id, request));
    }

    @Operation(summary = "小程序编辑菜品名称和图片")
    @PatchMapping("/{id}/name-image")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<DishResponse> updateNameAndImage(@PathVariable Long id,
                                                   @Valid @RequestBody DishNameImageUpdateRequest request) {
        return Result.success(dishService.updateNameAndImage(id, request));
    }
}
