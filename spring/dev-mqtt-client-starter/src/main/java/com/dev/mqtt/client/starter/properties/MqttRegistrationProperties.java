package com.dev.mqtt.client.starter.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * mqtt 注册属性
 *
 * @author zhuyouyi
 * @date 2022年07月04日
 */
@Getter
@Setter
@ConfigurationProperties(prefix = MqttRegistrationProperties.PREFIX)
public class MqttRegistrationProperties {

    /**
     * 前缀
     */
    public static final String PREFIX = "mqtt.registration";

    /**
     * 是否启用
     */
    public static final String ENABLED = "mqtt.registration.enabled";

    /**
     * 是否启用
     */
    private boolean enabled;
    /**
     * broker
     */
    private Broker broker = new Broker();

    /**
     * broker
     */
    @Setter
    @Getter
    public static class Broker extends EmqxBroker {

    }
}
