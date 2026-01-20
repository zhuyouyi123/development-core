package com.dev.mqtt.client.consumer.enums;

/**
 * 消费者状态
 *
 */
public enum ConsumerStatus {

    /**
     * 消费者创建但未启动
     */
    CREATE_JUST,
    /**
     * 运行中
     */
    RUNNING,
    /**
     * 已经Shutdown
     */
    SHUTDOWN_ALREADY;
}
