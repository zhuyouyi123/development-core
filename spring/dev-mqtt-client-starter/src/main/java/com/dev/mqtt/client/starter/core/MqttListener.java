package com.dev.mqtt.client.starter.core;


import com.dev.mqtt.client.consumer.pojo.ConsumeResult;
import com.dev.mqtt.client.consumer.pojo.Message;

/**
 * MqttListener
 *
 * @param <T> T
 */
public interface MqttListener<T extends Message> {

    /**
     * 处理消息
     *
     * @param message 消息
     * @return {@link ConsumeResult}
     */
    ConsumeResult onMessage(T message);

}
