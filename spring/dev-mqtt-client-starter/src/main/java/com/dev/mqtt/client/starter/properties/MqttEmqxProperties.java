package com.dev.mqtt.client.starter.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * mqtt Emqx属性
 *
 * @author zhuyouyi
 * @date 2021年05月12日
 */
@Getter
@Setter
@ConfigurationProperties(prefix = MqttEmqxProperties.PREFIX)
public class MqttEmqxProperties {

    /**
     * 前缀
     */
    public static final String PREFIX = "mqtt.emqx";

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
