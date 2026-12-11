package com.family.ordering.controller;

import com.family.ordering.common.result.Result;
import com.family.ordering.security.UserPrincipal;
import com.family.ordering.service.wechat.OrderReminderService;
import com.family.ordering.service.wechat.OrderReminderService.Subscription;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders/reminder")
@PreAuthorize("hasRole('CHEF')")
@RequiredArgsConstructor
public class OrderReminderController {

    private final OrderReminderService reminders;

    @GetMapping
    public Result<Subscription> subscription(@AuthenticationPrincipal UserPrincipal principal) {
        return Result.success(reminders.subscription(principal));
    }

    @PostMapping
    public Result<Subscription> subscribe(@AuthenticationPrincipal UserPrincipal principal,
                                          @Valid @RequestBody SubscribeRequest request) {
        return Result.success(reminders.subscribe(principal, request.code()));
    }

    public record SubscribeRequest(@NotBlank @Size(max = 128) String code) {
    }
}
