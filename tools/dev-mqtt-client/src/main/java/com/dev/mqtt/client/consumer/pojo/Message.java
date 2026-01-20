package com.dev.mqtt.client.consumer.pojo;


import lombok.Data;

import java.io.Serializable;

@Data
public class Message implements Serializable {

    private static final long serialVersionUID = -7046406285368310968L;

    /**
     * 主题
     */
    private String topic;
    /**
     * 服务质量等级
     */
    private int qos;
    /**
     * payload
     */
    private byte[] payload;
    /**
     * 开始消费时间（毫秒）
     */
    private long consumeAt;
}
