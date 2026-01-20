package com.dev.mqtt.client.starter.constants;

import com.hivemq.client.mqtt.datatypes.MqttQos;

/**
 * Mqtt常量
 *
 */
public class MqttConstants {

    /**
     * 注册MqttTemplate名称
     */
    public static final String REGISTRATION_MQTT_TEMPLATE_NAME = "registrationMqttTemplate";
    /**
     * MqttTemplate名称
     */
    public static final String MQTT_TEMPLATE_NAME = "mqttTemplate";

    /**
     * 默认订阅 QoS
     */
    public static final MqttQos DEFAULT_SUBSCRIBE_QOS = MqttQos.AT_LEAST_ONCE;
    /**
     * 默认生产 QoS
     */
    public static final MqttQos DEFAULT_PRODUCE_QOS = MqttQos.AT_LEAST_ONCE;

}
