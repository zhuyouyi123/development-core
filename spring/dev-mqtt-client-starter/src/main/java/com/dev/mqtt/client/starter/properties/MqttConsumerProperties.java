package com.dev.mqtt.client.starter.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Mqtt消费者属性
 *
 * @author zhuyouyi
 * @date 2021年05月12日
 */
@Getter
@Setter
@ConfigurationProperties(prefix = MqttConsumerProperties.PREFIX)
public class MqttConsumerProperties {

    /**
     * 前缀
     */
    public static final String PREFIX = "mqtt.consumer";

    /**
     * 群组
     */
    private String group = "default";
    /**
     * 订阅超时，单位秒
     */
    private int subscribeTimeout = 5;
    /**
     * 工作者数量
     */
    private int workerCount = Runtime.getRuntime().availableProcessors() << 1;
    /**
     * 工作队列大小
     */
    private int workerQueueSize = 1024;

}
