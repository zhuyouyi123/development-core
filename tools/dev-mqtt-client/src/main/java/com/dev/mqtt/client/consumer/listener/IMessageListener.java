package com.dev.mqtt.client.consumer.listener;


import com.dev.mqtt.client.consumer.pojo.ConsumeResult;
import com.dev.mqtt.client.consumer.pojo.Message;

/**
 * 接收到达的消息
 *
 * @author zyy
 */
public interface IMessageListener<T extends Message> {

    /**
     * 消费消息
     *
     * @param message extends {@link Message}
     * @return {@link ConsumeResult}
     */
    ConsumeResult consumeMessage(T message);

}
