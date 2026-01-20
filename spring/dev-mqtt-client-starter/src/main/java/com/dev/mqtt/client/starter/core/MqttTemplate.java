package com.dev.mqtt.client.starter.core;

import com.dev.common.stickythread.StickyThreadPoolExecutor;
import com.dev.common.stickythread.TaskCallback;
import com.dev.mqtt.client.starter.constants.MqttConstants;
import com.dev.mqtt.client.starter.properties.MqttProducerProperties;
import com.hivemq.client.mqtt.datatypes.MqttQos;
import com.hivemq.client.mqtt.datatypes.MqttTopicFilter;
import com.hivemq.client.mqtt.mqtt3.Mqtt3AsyncClient;
import com.hivemq.client.mqtt.mqtt3.message.publish.Mqtt3Publish;
import com.hivemq.client.mqtt.mqtt3.message.subscribe.suback.Mqtt3SubAck;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.DisposableBean;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * MqttTemplate
 *
 * @author zhuyouyi
 * @date 2021年05月31日
 */
@Slf4j
@RequiredArgsConstructor
public class MqttTemplate implements DisposableBean {

    private final Mqtt3AsyncClient client;
    private final MqttProducerProperties producerProperties;
    private final StickyThreadPoolExecutor produceExecutor;

    @Override
    public void destroy() {
        try {
            if (client.getState().isConnectedOrReconnect()) {
                client.disconnect().get(5, TimeUnit.SECONDS);
                log.info("mqtt client disconnect succeed, host:{}, port:{}", client.getConfig().getServerHost(), client.getConfig().getServerPort());
            }
        } catch (Exception e) {
            log.info("mqtt client disconnect failed, ex:{}", ExceptionUtils.getStackTrace(e));
        }
    }

    /**
     * 异步发送
     *
     * @param key     key
     * @param topic   topic
     * @param payload payload
     */
    public void asyncSend(String key, String topic, byte[] payload) {
        produceExecutor.execute(key, () -> syncSend(key, topic, payload), new TaskCallback<>() {
            @Override
            public void success(Void result) {

            }

            @Override
            public void failure(Throwable e) {
                log.error("async send failed ", e);
            }
        });
    }

    /**
     * 异步发送
     *
     * @param key      key
     * @param topic    topic
     * @param payload  payload
     * @param timeout  timeout
     * @param timeUnit {@link TimeUnit}
     */
    public void asyncSend(String key, String topic, byte[] payload, long timeout, TimeUnit timeUnit) {
        produceExecutor.execute(key, () -> syncSend(key, topic, payload, timeout, timeUnit), new TaskCallback<Boolean>() {
            @Override
            public void success(Boolean result) {
            }

            @Override
            public void failure(Throwable e) {
                log.error("async send failed ", e);
            }
        });
    }

    /**
     * 异步发送，有回调方法
     *
     * @param key      key
     * @param topic    topic
     * @param payload  payload
     * @param timeout  timeout
     * @param timeUnit {@link TimeUnit}
     * @param callback {@link TaskCallback}
     */
    public void asyncSend(String key, String topic, byte[] payload, long timeout, TimeUnit timeUnit, TaskCallback<Boolean> callback) {
        produceExecutor.execute(key, () -> syncSend(key, topic, payload, timeout, timeUnit), callback);
    }

    /**
     * 同步发送
     *
     * @param key     key
     * @param topic   topic
     * @param payload payload
     */
    public void syncSend(String key, String topic, byte[] payload) {
        try {
            client.publishWith()
                    .topic(topic)
                    .qos(getOrDefault())
                    .payload(payload)
                    .send()
                    .get(producerProperties.getSendTimeout(), TimeUnit.SECONDS);
        } catch (Exception ex) {
            log.error("sync send failed, key:{}, topic:{}, ex:{}",
                    key, topic, ExceptionUtils.getStackTrace(ex));
        }
    }

    /**
     * 同步发送
     *
     * @param key      key
     * @param topic    topic
     * @param payload  payload
     * @param timeout  timeout
     * @param timeUnit {@link TimeUnit}
     * @return true ：发送成功
     */
    public boolean syncSend(String key, String topic, byte[] payload, long timeout, TimeUnit timeUnit) {
        try {
            client.publishWith()
                    .topic(topic)
                    .qos(getOrDefault())
                    .payload(payload)
                    .send()
                    .get(timeout, timeUnit);
            return true;
        } catch (Exception ex) {
            log.error("sync send failed, key:{}, topic:{}, ex:{}",
                    key, topic, ExceptionUtils.getStackTrace(ex));
            throw new RuntimeException(ex);
        }
    }

    /**
     * 订阅
     *
     * @param topicFilter topic过滤器
     * @param callback    {@link Consumer}
     * @return {@link CompletableFuture}
     */
    public CompletableFuture<Mqtt3SubAck> subscribe(String topicFilter, Consumer<Mqtt3Publish> callback) {
        return client.subscribeWith()
                .topicFilter(topicFilter)
                .qos(getOrDefault())
                .callback(callback)
                .send();
    }

    /**
     * 订阅
     *
     * @param topicFilter {@link MqttTopicFilter}
     * @param callback    {@link Consumer}
     * @return {@link CompletableFuture}
     */
    public CompletableFuture<Mqtt3SubAck> subscribe(MqttTopicFilter topicFilter, Consumer<Mqtt3Publish> callback) {
        return client.subscribeWith()
                .topicFilter(topicFilter)
                .qos(getOrDefault())
                .callback(callback)
                .send();
    }

    /**
     * 取消订阅
     *
     * @param topicFilter topic过滤器
     * @return {@link CompletableFuture}
     */
    public CompletableFuture<Void> unsubscribe(String topicFilter) {
        return client.unsubscribeWith().topicFilter(topicFilter).send();
    }

    /**
     * 取消订阅
     *
     * @param topicFilter {@link MqttTopicFilter}
     * @return {@link CompletableFuture}
     */
    public CompletableFuture<Void> unsubscribe(MqttTopicFilter topicFilter) {
        return client.unsubscribeWith().topicFilter(topicFilter).send();
    }

    private MqttQos getOrDefault() {
        return Optional.ofNullable(MqttQos.fromCode(producerProperties.getQos())).orElse(MqttConstants.DEFAULT_PRODUCE_QOS);
    }
}
