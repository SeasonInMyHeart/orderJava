package com.family.ordering.service.wechat;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.family.ordering.config.WechatOrderProperties;
import com.family.ordering.service.wechat.OrderReminderService.OrderCreated;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

class OrderReminderServiceTests {

    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private final WechatMiniProgramClient wechat = mock(WechatMiniProgramClient.class);
    private final OrderCreated event = new OrderCreated(7L, LocalDateTime.of(2026, 12, 11, 18, 30));

    @Test
    void disabledConfigurationDoesNotQueryOrSend() {
        var properties = new WechatOrderProperties("", "", "", "", "", "", "formal");
        new OrderReminderService(properties, wechat, jdbc).onOrderCreated(event);
        verifyNoInteractions(jdbc, wechat);
    }

    @Test
    void doesNotSendWhenAnotherOrderClaimedTheSubscription() throws Exception {
        stubRecipient();
        service().onOrderCreated(event);
        verifyNoInteractions(wechat);
    }

    @Test
    void sendsOnlyToTheClaimedRecipientWithTheConfiguredFields() throws Exception {
        stubRecipient();
        when(jdbc.update(anyString(), eq(2L), eq("test-app"), eq("test-template"), eq("chef-open-id")))
                .thenReturn(1);

        service().onOrderCreated(event);

        verify(wechat).sendOrderReminder("chef-open-id", Map.of(
                "thing1", Map.of("value", "家里有新的点菜"),
                "time2", Map.of("value", "2026-12-11 18:30")));
    }

    private OrderReminderService service() {
        var properties = new WechatOrderProperties(
                "test-app", "test-secret", "test-chef", "test-template", "thing1", "time2", "formal");
        return new OrderReminderService(properties, wechat, jdbc);
    }

    private void stubRecipient() throws Exception {
        ResultSet row = mock(ResultSet.class);
        when(row.getLong("user_id")).thenReturn(2L);
        when(row.getString("open_id")).thenReturn("chef-open-id");
        when(jdbc.query(anyString(), ArgumentMatchers.<RowMapper<Object>>any(),
                eq("test-chef"), eq("test-app"), eq("test-template")))
                .thenAnswer(invocation -> {
                    RowMapper<Object> mapper = invocation.getArgument(1);
                    return List.of(mapper.mapRow(row, 0));
                });
    }
}
