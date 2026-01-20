package com.dev.mqtt.client.consumer;

import com.dev.common.stickythread.StickyThreadPoolExecutor;
import com.dev.mqtt.client.consumer.listener.IMessageListener;
import com.dev.mqtt.client.consumer.pojo.SslwMessage;
import com.dev.mqtt.client.exception.MqttConsumeException;
import com.hivemq.client.internal.mqtt.datatypes.MqttTopicFilterImpl;
import com.hivemq.client.mqtt.datatypes.MqttTopicFilter;
import com.hivemq.client.mqtt.mqtt3.Mqtt3AsyncClient;
import com.hivemq.client.mqtt.mqtt3.message.publish.Mqtt3Publish;

import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.stream.IntStream;

/**
 * 默认Single Single-Level-Wildcard消费者
 *
 * @author zhuyouyi
 * @date 2021年05月28日
 */
@Slf4j
public class DefaultSslwConsumer extends AbstractConsumer<SslwMessage> {

    private int wildcardLevelIndex = 0;

    /**
     * 构造器
     *
     * @param consumerGroup   消费组
     * @param topicFilter     topic filter
     * @param client          {@link Mqtt3AsyncClient}
     * @param messageListener {@link IMessageListener}
     * @param executor        {@link StickyThreadPoolExecutor}
     */
    public DefaultSslwConsumer(String consumerGroup, String topicFilter,
                               Mqtt3AsyncClient client, IMessageListener<SslwMessage> messageListener,
                               StickyThreadPoolExecutor executor) {
        super(consumerGroup, topicFilter, client, messageListener, executor);
    }

    /**
     * start
     */
    @Override
    void doStart() {

        MqttTopicFilterImpl topicFilter = MqttTopicFilterImpl.of(getTopicFilter());

        if (!topicFilter.containsSingleLevelWildcard()) {
            throw new MqttConsumeException("Topic filter must have SingleLevelWildcard");
        }

        List<String> levels = topicFilter.getLevels();
        if (levels.stream().filter(level -> level.equals(String.valueOf(MqttTopicFilter.SINGLE_LEVEL_WILDCARD))).count() != 1) {
            throw new MqttConsumeException("Topic filter must have single SingleLevelWildcard");
        }

        wildcardLevelIndex = IntStream.range(0, levels.size())
                .filter(i -> levels.get(i).equals(String.valueOf(MqttTopicFilter.SINGLE_LEVEL_WILDCARD)))
                .findFirst()
                .orElse(0);
    }

    /**
     * 创建新消息实例
     *
     * @return 返回 消息实例
     */
    @Override
    SslwMessage newMsgInstance() {
        return new SslwMessage();
    }

    /**
     * 解析消息
     *
     * @param publish {@link Mqtt3Publish}
     * @param msg     消息
     */
    @Override
    void doParse(Mqtt3Publish publish, SslwMessage msg) {
        msg.setIdentifier(publish.getTopic().getLevels().get(wildcardLevelIndex));
    }

    /**
     * 执行器key
     *
     * @param msg 消息
     * @return {@link String}
     */
    @Override
    String executorKey(SslwMessage msg) {
        return msg.getIdentifier();
    }
}
