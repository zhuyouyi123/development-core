package com.dev.mqtt.client.starter.properties;

import com.dev.mqtt.client.starter.constants.enums.MqttDeploymentModeEnum;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Mqtt状态属性
 *
 */
@Getter
@Setter
@ConfigurationProperties(prefix = MqttStateProperties.PREFIX)
public class MqttStateProperties {

    /**
     * 前缀
     */
    public static final String PREFIX = "mqtt.state";
    /**
     * 是否启用
     */
    public static final String ENABLED = "mqtt.state.enabled";
    /**
     * 部署模式
     */
    public static final String DEPLOYMENT_MODE = "mqtt.state.deployment-mode";

    /**
     * 是否启用
     */
    private boolean enabled = false;
    /**
     * 部署模式，{@link MqttDeploymentModeEnum}
     */
    private String deploymentMode = MqttDeploymentModeEnum.STANDALONE.getTag();
}
