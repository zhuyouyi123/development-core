package com.dev.mqtt.client.consumer;

import com.dev.common.stickythread.StickyThreadPoolExecutor;
import com.dev.mqtt.client.consumer.listener.IMessageListener;
import com.dev.mqtt.client.consumer.pojo.Message;
import com.hivemq.client.mqtt.mqtt3.Mqtt3AsyncClient;
import com.hivemq.client.mqtt.mqtt3.message.publish.Mqtt3Publish;
import lombok.extern.slf4j.Slf4j;

/**
 * 默认消费者
 *
 * @author zhuyouyi
 * @date 2021年08月09日
 */
@Slf4j
public class DefaultConsumer extends AbstractConsumer<Message> {

    /**
     * 构造器
     *
     * @param consumerGroup   消费组
     * @param topicFilter     topic filter
     * @param client          {@link Mqtt3AsyncClient}
     * @param messageListener {@link IMessageListener}
     * @param executor        {@link StickyThreadPoolExecutor}
     */
    public DefaultConsumer(String consumerGroup, String topicFilter,
                           Mqtt3AsyncClient client, IMessageListener<Message> messageListener,
                           StickyThreadPoolExecutor executor) {
        super(consumerGroup, topicFilter, client, messageListener, executor);
    }

    /**
     * start
     */
    @Override
    void doStart() {
    }

    /**
     * 创建新消息实例
     *
     * @return 返回 消息实例
     */
    @Override
    Message newMsgInstance() {
        return new Message();
    }

    /**
     * 解析消息
     *
     * @param publish {@link Mqtt3Publish}
     * @param msg     消息
     */
    @Override
    void doParse(Mqtt3Publish publish, Message msg) {
    }

    /**
     * 执行器key
     *
     * @param msg 消息
     * @return {@link String}
     */
    @Override
    String executorKey(Message msg) {
        return msg.toString();
    }
}
