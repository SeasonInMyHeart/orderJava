package com.family.ordering.service.wechat;

import com.family.ordering.common.exception.BusinessException;
import com.family.ordering.common.result.ResultCode;
import com.family.ordering.config.WechatOrderProperties;
import com.family.ordering.security.UserPrincipal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderReminderService {

    private static final DateTimeFormatter ORDER_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final WechatOrderProperties properties;
    private final WechatMiniProgramClient wechat;
    private final JdbcTemplate jdbc;

    public Subscription subscription(UserPrincipal principal) {
        if (!isRecipient(principal)) return new Subscription(null, false);
        Boolean armed = jdbc.queryForObject("""
                SELECT EXISTS (
                    SELECT 1 FROM chef_order_reminder
                    WHERE user_id = ? AND app_id = ? AND template_id = ? AND armed = 1
                )
                """, Boolean.class, principal.getUser().getId(), properties.appId(), properties.templateId());
        return new Subscription(properties.templateId(), Boolean.TRUE.equals(armed));
    }

    public Subscription subscribe(UserPrincipal principal, String code) {
        if (!isRecipient(principal)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "当前账号未配置微信点单提醒");
        }
        try {
            String openId = wechat.exchangeOpenId(code);
            jdbc.update("""
                    INSERT INTO chef_order_reminder (user_id, app_id, template_id, open_id, armed)
                    VALUES (?, ?, ?, ?, 1)
                    ON DUPLICATE KEY UPDATE app_id = ?, template_id = ?, open_id = ?, armed = 1
                    """, principal.getUser().getId(), properties.appId(), properties.templateId(), openId,
                    properties.appId(), properties.templateId(), openId);
            return new Subscription(properties.templateId(), true);
        } catch (WechatMiniProgramClient.WechatRequestException exception) {
            log.warn("微信提醒订阅绑定失败，微信错误码 {}", exception.code());
            throw new BusinessException(ResultCode.BAD_REQUEST, "微信授权绑定失败，请重新订阅");
        }
    }

    @Async
    @TransactionalEventListener
    public void onOrderCreated(OrderCreated event) {
        if (!properties.enabled()) return;
        try {
            List<Recipient> recipients = jdbc.query("""
                    SELECT r.user_id, r.open_id
                    FROM chef_order_reminder r JOIN sys_user u ON u.id = r.user_id
                    WHERE u.username = ? AND u.role = 'CHEF' AND u.status = 1
                        AND r.app_id = ? AND r.template_id = ? AND r.armed = 1
                    """, (rs, row) -> new Recipient(rs.getLong("user_id"), rs.getString("open_id")),
                    properties.chefUsername(), properties.appId(), properties.templateId());
            if (recipients.isEmpty()) return;
            Recipient recipient = recipients.get(0);
            int claimed = jdbc.update("""
                    UPDATE chef_order_reminder SET armed = 0
                    WHERE user_id = ? AND app_id = ? AND template_id = ? AND open_id = ? AND armed = 1
                    """, recipient.userId(), properties.appId(), properties.templateId(), recipient.openId());
            if (claimed != 1) return;

            Map<String, Map<String, String>> data = new HashMap<>();
            data.put(properties.textKey(), Map.of("value", "家里有新的点菜"));
            if (!properties.timeKey().isBlank()) {
                String time = properties.timeKey().startsWith("date")
                        ? event.createdAt().toLocalDate().toString() : event.createdAt().format(ORDER_TIME);
                data.put(properties.timeKey(), Map.of("value", time));
            }
            wechat.sendOrderReminder(recipient.openId(), data);
        } catch (WechatMiniProgramClient.WechatRequestException exception) {
            log.warn("订单 {} 的微信提醒未送达，微信错误码 {}", event.orderId(), exception.code());
        } catch (RuntimeException exception) {
            log.warn("订单 {} 的微信提醒未发送，异常类型 {}", event.orderId(), exception.getClass().getSimpleName());
        }
    }

    private boolean isRecipient(UserPrincipal principal) {
        return properties.enabled() && properties.chefUsername().equals(principal.getUsername())
                && "CHEF".equals(principal.getUser().getRole());
    }

    public record Subscription(String templateId, boolean armed) {
    }

    public record OrderCreated(Long orderId, LocalDateTime createdAt) {
    }

    private record Recipient(long userId, String openId) {
    }
}
