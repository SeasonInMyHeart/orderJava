package com.family.ordering.controller;

import com.family.ordering.common.result.Result;
import com.family.ordering.dto.request.OrderStatusUpdateRequest;
import com.family.ordering.dto.response.OrderResponse;
import com.family.ordering.dto.response.PageResponse;
import com.family.ordering.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "后台订单管理")
@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {

    private final OrderService orderService;

    @Operation(summary = "后台查询订单")
    @GetMapping
    public Result<PageResponse<OrderResponse>> list(@RequestParam(required = false) String status,
                                                    @RequestParam(defaultValue = "1") Long pageNo,
                                                    @RequestParam(defaultValue = "10") Long pageSize) {
        return Result.success(orderService.pageForAdmin(status, pageNo, pageSize));
    }

    @Operation(summary = "后台查询订单详情")
    @GetMapping("/{id}")
    public Result<OrderResponse> detail(@PathVariable Long id) {
        return Result.success(orderService.getForAdmin(id));
    }

    @Operation(summary = "更新订单状态")
    @PatchMapping("/{id}/status")
    public Result<OrderResponse> updateStatus(@PathVariable Long id,
                                              @Valid @RequestBody OrderStatusUpdateRequest request) {
        return Result.success(orderService.updateStatus(id, request.getStatus()));
    }
}
