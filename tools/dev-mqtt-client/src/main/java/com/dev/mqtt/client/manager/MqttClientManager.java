package com.dev.mqtt.client.manager;

import com.dev.mqtt.client.enums.MqttClientTypeEnum;
import com.hivemq.client.mqtt.mqtt3.Mqtt3AsyncClient;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MQTT 客户端管理器
 *
 * @author zhuyouyi
 * @date 2021年05月29日
 */
@Slf4j
public class MqttClientManager implements IMqttClientManager {

    /**
     * 客户端缓存
     * key -> 客户端类型，客户端，value -> {@link Mqtt3AsyncClient}
     */
    private final Map<MqttClientTypeEnum, Mqtt3AsyncClient> clientMap = new ConcurrentHashMap<>();

    /**
     * 注册客户端
     *
     * @param typeEnum {@link MqttClientTypeEnum}
     * @param client   {@link Mqtt3AsyncClient}
     */
    @Override
    public void register(MqttClientTypeEnum typeEnum, Mqtt3AsyncClient client) {
        clientMap.put(typeEnum, client);
    }

    /**
     * 获取客户端
     *
     * @param typeEnum {@link MqttClientTypeEnum}
     * @return {@link Mqtt3AsyncClient}
     */
    @Override
    public Mqtt3AsyncClient get(MqttClientTypeEnum typeEnum) {
        return clientMap.get(typeEnum);
    }

    /**
     * 客户端是否存在
     *
     * @param typeEnum {@link MqttClientTypeEnum}
     * @return true：存在
     */
    @Override
    public boolean exists(MqttClientTypeEnum typeEnum) {
        return clientMap.containsKey(typeEnum);
    }

}
