package com.dev.mqtt.client.starter.support;

import com.dev.common.stickythread.StickyThreadPoolExecutor;
import com.dev.mqtt.client.consumer.AbstractConsumer;
import com.dev.mqtt.client.consumer.DefaultConsumer;
import com.dev.mqtt.client.consumer.DefaultSslwConsumer;
import com.dev.mqtt.client.consumer.listener.IMessageListener;
import com.dev.mqtt.client.consumer.pojo.ConsumeResult;
import com.dev.mqtt.client.consumer.pojo.Message;
import com.dev.mqtt.client.consumer.pojo.SslwMessage;
import com.dev.mqtt.client.enums.MqttClientTypeEnum;
import com.dev.mqtt.client.starter.core.MqttListener;
import com.hivemq.client.internal.mqtt.datatypes.MqttTopicFilterImpl;
import com.hivemq.client.mqtt.datatypes.MqttQos;
import com.hivemq.client.mqtt.mqtt3.Mqtt3AsyncClient;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.SmartLifecycle;
import org.springframework.util.Assert;

import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;

/**
 * 默认MqttListener容器
 *
 * @author zhuyouyi
 * @date 2021年05月27日
 */
@Slf4j
public class DefaultMqttListenerContainer implements MqttListenerContainer, InitializingBean, SmartLifecycle {

    @Setter
    private String consumerGroup;
    @Setter
    private String topicFilter;
    @Setter
    private MqttQos subscribeQos;
    @Setter
    private MqttClientTypeEnum clientType;
    @Setter
    private int subscribeTimeout;
    @Setter
    private boolean sharedSubscribe;
    @Setter
    private MqttListener mqttListener;
    @Setter
    private Mqtt3AsyncClient client;
    @Setter
    private StickyThreadPoolExecutor executor;
    @Setter
    private MqttQos produceQos;
    @Setter
    private int sendTimeout;

    private volatile boolean running;
    private AbstractConsumer consumer;

    @Override
    public void destroy() throws Exception {
        this.setRunning(false);
        if (Objects.nonNull(consumer)) {
            consumer.shutdown();
        }
        log.info("container destroyed, {}", this.toString());
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        initConsumer();
    }

    @Override
    public void start() {
        if (this.isRunning()) {
            throw new IllegalStateException("container already running. " + this.toString());
        }

        consumer.start();
        this.setRunning(true);

        log.info("running container: {}", this.toString());
    }

    @Override
    public void stop() {
        if (this.isRunning()) {
            if (Objects.nonNull(consumer)) {
                consumer.shutdown();
            }
            this.setRunning(false);
        }
    }

    @Override
    public boolean isRunning() {
        return this.running;
    }

    @Override
    public boolean isAutoStartup() {
        return true;
    }

    @Override
    public void stop(Runnable callback) {
        this.stop();
        callback.run();
    }

    @Override
    public int getPhase() {
        // 确保最后Start，最先Destroy
        return Integer.MAX_VALUE;
    }

    private void setRunning(boolean running) {
        this.running = running;
    }

    private void initConsumer() {

        Assert.notNull(consumerGroup, "Property 'consumerGroup' is required");
        Assert.notNull(topicFilter, "Property 'topicFilter' is required");
        Assert.notNull(clientType, "Property 'clientType' is required");

        MqttTopicFilterImpl topicFilterImpl = MqttTopicFilterImpl.of(topicFilter);
        List<String> levels = topicFilterImpl.getLevels();
        // 目前只支持单个主题订阅，后期有需求可在此拓展
        if (topicFilterImpl.containsSingleLevelWildcard()) {
            // if (levels.stream().filter(level -> level.equals(String.valueOf(MqttTopicFilter.SINGLE_LEVEL_WILDCARD))).count() == 1) {
            consumer = new DefaultSslwConsumer(consumerGroup, topicFilter, client, new DefaultSslwMessageListener(), executor);
            // } else {
            // consumer = new DefaultMslwConsumer(consumerGroup, topicFilter, client, new DefaultMslwMessageListener(), executor);
            // }
        } else if (!topicFilterImpl.containsWildcards()) {
            consumer = new DefaultConsumer(consumerGroup, topicFilter, client, new DefaultMessageListener(), executor);
        } else {
            throw new IllegalArgumentException("Property 'topicFilter' is not support");
        }

        consumer.setSubscribeTimeout(subscribeTimeout);
        consumer.setSharedSubscribe(sharedSubscribe);
        consumer.setSubscribeQos(subscribeQos);
        consumer.setProduceQos(produceQos);
        consumer.setSendTimeout(sendTimeout);
    }

    public class DefaultSslwMessageListener implements IMessageListener<SslwMessage> {

        @Override
        public ConsumeResult consumeMessage(SslwMessage message) {
            return mqttListener.onMessage(message);
        }
    }


    public class DefaultMessageListener implements IMessageListener<Message> {

        @Override
        public ConsumeResult consumeMessage(Message message) {
            return mqttListener.onMessage(message);
        }
    }

    @Override
    public String toString() {
        return new StringJoiner(", ", DefaultMqttListenerContainer.class.getSimpleName() + "[", "]")
                .add("consumerGroup='" + consumerGroup + "'")
                .add("topicFilter='" + topicFilter + "'")
                .add("subscribeQos=" + subscribeQos)
                .add("clientType=" + clientType)
                .add("sharedSubscribe=" + sharedSubscribe)
                .add("produceQos=" + produceQos)
                .add("sendTimeout=" + sendTimeout)
                .toString();
    }
}
