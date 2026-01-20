package com.dev.mqtt.client.starter.annotation;

import com.dev.mqtt.client.enums.MqttClientTypeEnum;
import com.hivemq.client.mqtt.datatypes.MqttQos;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Mqtt消息监听
 *
 * @author zhuyouyi
 * @date 2021年05月27日
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface MqttMessageListener {

    /**
     * 主题过滤器
     */
    String topicFilter();

    /**
     * 服务质量等级
     */
    MqttQos qos() default MqttQos.AT_LEAST_ONCE;

    /**
     * 客户端类型，决定使用哪个客户端来处理该topic
     */
    MqttClientTypeEnum clientType() default MqttClientTypeEnum.BUSINESS;

    /**
     * 是否可共享订阅
     */
    boolean shareable() default true;

}
