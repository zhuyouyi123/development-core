package com.dev.mqtt.client.consumer.pojo;

import com.alibaba.fastjson.JSON;
import lombok.Data;

import java.nio.charset.StandardCharsets;

@Data
public class ConsumeResult {

    /**
     * 是否消费成功
     */
    private boolean success;
    /**
     * 错误信息
     */
    private String errorMsg;
    /**
     * 时间戳
     */
    private long timestamp;
    /**
     * 是否需要回复
     */
    private boolean ack;
    /**
     * 回复的topic
     */
    private String ackTopic;
    /**
     * 回复的消息
     */
    private byte[] ackMessage;

    /**
     * 失败
     *
     * @param errorMsg 错误信息
     * @return {@link ConsumeResult}
     */
    public static ConsumeResult fail(String errorMsg) {
        ConsumeResult result = new ConsumeResult();
        result.setSuccess(false);
        result.setAck(false);
        result.setErrorMsg(errorMsg);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    /**
     * 成功
     *
     * @return {@link ConsumeResult}
     */
    public static ConsumeResult successWithNoAck() {
        ConsumeResult result = new ConsumeResult();
        result.setSuccess(true);
        result.setAck(false);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    /**
     * 成功
     *
     * @param topic topic
     * @param obj   obj
     * @return {@link ConsumeResult}
     */
    public static ConsumeResult successWithAck(String topic, Object obj) {
        ConsumeResult result = new ConsumeResult();
        result.setSuccess(true);
        result.setAck(true);
        result.setAckTopic(topic);
        result.setAckMessage(JSON.toJSONString(obj).getBytes(StandardCharsets.UTF_8));
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    /**
     * 成功
     *
     * @param topic     topic
     * @param byteArray byteArray
     * @return {@link ConsumeResult}
     */
    public static ConsumeResult successWithAck(String topic, byte[] byteArray) {
        ConsumeResult result = new ConsumeResult();
        result.setSuccess(true);
        result.setAck(true);
        result.setAckTopic(topic);
        result.setAckMessage(byteArray);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

}
