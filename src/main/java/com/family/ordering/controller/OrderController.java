package com.family.ordering.controller;

import com.family.ordering.common.result.Result;
import com.family.ordering.dto.request.OrderCreateRequest;
import com.family.ordering.dto.response.OrderResponse;
import com.family.ordering.dto.response.PageResponse;
import com.family.ordering.security.UserPrincipal;
import com.family.ordering.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "小程序点菜订单接口")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "提交点菜单")
    @PostMapping
    public Result<OrderResponse> create(@Valid @RequestBody OrderCreateRequest request,
                                        @AuthenticationPrincipal UserPrincipal principal) {
        return Result.success(orderService.create(request, principal));
    }

    @Operation(summary = "修改今天未确认的点菜单")
    @PatchMapping("/{id}")
    public Result<OrderResponse> edit(@PathVariable Long id,
                                      @Valid @RequestBody OrderCreateRequest request,
                                      @AuthenticationPrincipal UserPrincipal principal) {
        return Result.success(orderService.editMyOrder(id, request, principal));
    }

    @Operation(summary = "查询我的点菜单")
    @GetMapping("/my")
    public Result<PageResponse<OrderResponse>> listMyOrders(@AuthenticationPrincipal UserPrincipal principal,
                                                            @RequestParam(defaultValue = "1") Long pageNo,
                                                            @RequestParam(defaultValue = "10") Long pageSize,
                                                            @RequestParam(defaultValue = "false") boolean today) {
        return Result.success(orderService.listMyOrders(principal, pageNo, pageSize, today));
    }

    @Operation(summary = "查询我的点菜单详情")
    @GetMapping("/{id}")
    public Result<OrderResponse> detail(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal) {
        return Result.success(orderService.getMyOrder(id, principal));
    }

    @Operation(summary = "取消我的待处理点菜单")
    @PatchMapping("/{id}/cancel")
    public Result<OrderResponse> cancel(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal) {
        return Result.success(orderService.cancelMyOrder(id, principal));
    }

    @Operation(summary = "小程序厨师/管理员查询订单")
    @GetMapping("/manage")
    @PreAuthorize("hasAnyRole('CHEF','ADMIN')")
    public Result<PageResponse<OrderResponse>> listManageOrders(@RequestParam(required = false) String status,
                                                                @RequestParam(defaultValue = "1") Long pageNo,
                                                                @RequestParam(defaultValue = "10") Long pageSize) {
        return Result.success(orderService.pageForAdmin(status, pageNo, pageSize));
    }

    @Operation(summary = "小程序厨师/管理员查询订单详情")
    @GetMapping("/manage/{id}")
    @PreAuthorize("hasAnyRole('CHEF','ADMIN')")
    public Result<OrderResponse> manageDetail(@PathVariable Long id) {
        return Result.success(orderService.getForAdmin(id));
    }

    @Operation(summary = "小程序厨师确认订单")
    @PatchMapping("/{id}/confirm")
    @PreAuthorize("hasAnyRole('CHEF','ADMIN')")
    public Result<OrderResponse> confirm(@PathVariable Long id) {
        return Result.success(orderService.confirmOrder(id));
    }
}
