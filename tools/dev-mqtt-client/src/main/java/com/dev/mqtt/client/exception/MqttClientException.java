package com.dev.mqtt.client.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Mqtt客户端异常
 *
 */
@Data
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class MqttClientException extends RuntimeException {

    private static final long serialVersionUID = -6351999839589830960L;

    /**
     * 信息
     */
    private String message;

    public MqttClientException(Throwable cause) {
        super(cause);
    }
}
