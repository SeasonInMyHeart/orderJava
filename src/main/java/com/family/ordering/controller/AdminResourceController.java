package com.family.ordering.controller;

import com.family.ordering.common.result.Result;
import com.family.ordering.dto.response.ImageResourceResponse;
import com.family.ordering.service.ResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "后台资源管理")
@RestController
@RequestMapping("/api/admin/resources")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminResourceController {

    private final ResourceService resourceService;

    @Operation(summary = "后台查询图片资源列表")
    @GetMapping("/images")
    public Result<List<ImageResourceResponse>> listImages(@RequestParam(required = false) String keyword) {
        return Result.success(resourceService.listImages(keyword));
    }
}
