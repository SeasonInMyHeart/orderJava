package com.family.ordering.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("app.wechat-order")
public record WechatOrderProperties(
        @DefaultValue("") String appId,
        @DefaultValue("") String appSecret,
        @DefaultValue("") String chefUsername,
        @DefaultValue("") String templateId,
        @DefaultValue("") String textKey,
        @DefaultValue("") String timeKey,
        @DefaultValue("formal") String miniprogramState) {

    public boolean enabled() {
        return !appId.isBlank() && !appSecret.isBlank() && !chefUsername.isBlank()
                && !templateId.isBlank() && textKey.matches("thing[0-9]+")
                && (timeKey.isBlank() || timeKey.matches("(time|date)[0-9]+"));
    }
}
