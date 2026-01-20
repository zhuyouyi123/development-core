package com.dev.mqtt.client.starter.properties;

import com.dev.mqtt.client.starter.constants.MqttConstants;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Mqtt生产者属性
 *
 * @author zhuyouyi
 * @date 2021年05月12日
 */
@Getter
@Setter
@ConfigurationProperties(prefix = MqttProducerProperties.PREFIX)
public class MqttProducerProperties {

    /**
     * 前缀
     */
    public static final String PREFIX = "mqtt.producer";

    /**
     * qos
     */
    private int qos = MqttConstants.DEFAULT_PRODUCE_QOS.getCode();
    /**
     * 工作者数量
     */
    private int workerCount = Runtime.getRuntime().availableProcessors() << 1;
    /**
     * 工作队列大小
     */
    private int workerQueueSize = 1024;
    /**
     * 发送超时，单位秒
     */
    private int sendTimeout = 5;

}
