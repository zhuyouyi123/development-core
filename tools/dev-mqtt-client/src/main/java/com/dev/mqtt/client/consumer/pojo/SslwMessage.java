package com.dev.mqtt.client.consumer.pojo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * Single Single-Level-Wildcard消息
 * <p>
 * 适用于单个单层通配符的主题过滤器订阅
 * 如订阅aaa/+/json，则identifier为+所在的id信息
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SslwMessage extends Message {
    @Serial
    private static final long serialVersionUID = 1474909445368038044L;

    /**
     * 标识符，e.g. 设备mac、建筑id
     */
    private String identifier;

}
