package com.dev.mqtt.client.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Mqtt消费异常
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MqttConsumeException extends RuntimeException {

    /**
     * 构造器
     *
     * @param message 异常信息
     */
    public MqttConsumeException(String message) {
        super(message);
    }
}
