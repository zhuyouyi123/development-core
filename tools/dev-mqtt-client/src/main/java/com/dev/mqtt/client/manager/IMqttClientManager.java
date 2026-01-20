package com.dev.mqtt.client.manager;

import com.dev.mqtt.client.enums.MqttClientTypeEnum;
import com.hivemq.client.mqtt.mqtt3.Mqtt3AsyncClient;

/**
 * MQTT 客户端管理器
 *
 * @author zhuyouyi
 * @date 2022年05月05日
 */
public interface IMqttClientManager {

    /**
     * 注册客户端
     *
     * @param typeEnum {@link MqttClientTypeEnum}
     * @param client   {@link Mqtt3AsyncClient}
     */
    void register(MqttClientTypeEnum typeEnum, Mqtt3AsyncClient client);

    /**
     * 获取客户端
     *
     * @param typeEnum {@link MqttClientTypeEnum}
     * @return {@link Mqtt3AsyncClient}
     */
    Mqtt3AsyncClient get(MqttClientTypeEnum typeEnum);

    /**
     * 客户端是否存在
     *
     * @param typeEnum {@link MqttClientTypeEnum}
     * @return true：存在
     */
    boolean exists(MqttClientTypeEnum typeEnum);
}
