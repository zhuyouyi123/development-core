package com.dev.mqtt.client.starter.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

/**
 * MQTT 部署模式
 */
@Getter
@AllArgsConstructor
public enum MqttDeploymentModeEnum {

    /**
     * 单机
     */
    STANDALONE("standalone"),
    /**
     * 集群
     */
    CLUSTER("cluster"),
    ;

    private final String tag;

    /**
     * 获取
     *
     * @param tag tag
     * @return {@link MqttDeploymentModeEnum}
     */
    public static MqttDeploymentModeEnum getByTag(String tag) {
        return Optional.ofNullable(tag)
                .flatMap(t -> Arrays.stream(values()).filter(e -> e.tag.equals(t)).findFirst())
                .orElse(null);
    }
}
