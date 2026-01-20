package com.dev.mqtt.client.consumer.handle;


import com.dev.mqtt.client.consumer.pojo.ConsumeResult;

/**
 * Mqtt处理器
 *
 */
public interface IMessageHandler<T> {

    /**
     * 处理前
     *
     * @param obj 消费实体对象
     */
    void preHandle(T obj);

    /**
     * 处理
     *
     * @param obj 消费实体对象
     * @return {@link ConsumeResult}
     */
    ConsumeResult handle(T obj);

    /**
     * 处理后
     *
     * @param obj 消费实体对象
     */
    void afterHandle(T obj);
}
