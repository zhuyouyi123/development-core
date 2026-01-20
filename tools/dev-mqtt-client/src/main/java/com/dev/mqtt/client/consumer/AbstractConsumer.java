package com.dev.mqtt.client.consumer;

import com.dev.common.stickythread.StickyThreadPoolExecutor;
import com.dev.mqtt.client.consumer.enums.ConsumerStatus;
import com.dev.mqtt.client.consumer.listener.IMessageListener;
import com.dev.mqtt.client.consumer.pojo.ConsumeResult;
import com.dev.mqtt.client.consumer.pojo.Message;
import com.dev.mqtt.client.exception.MqttClientException;
import com.hivemq.client.internal.mqtt.datatypes.MqttSharedTopicFilterImpl;
import com.hivemq.client.mqtt.datatypes.MqttQos;
import com.hivemq.client.mqtt.datatypes.MqttTopicFilter;
import com.hivemq.client.mqtt.mqtt3.Mqtt3AsyncClient;
import com.hivemq.client.mqtt.mqtt3.message.publish.Mqtt3Publish;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;

import java.util.concurrent.TimeUnit;

/**
 * 抽象的消费者
 *
 * @param <T> 消息类
 * @author zhuyouyi
 * @date 2021年05月30日
 */
@Slf4j
@RequiredArgsConstructor
public abstract class AbstractConsumer<T extends Message> implements IConsumer {

    /**
     * 消费者组
     */
    private final String consumerGroup;
    /**
     * topic filter
     */
    @Getter(AccessLevel.PROTECTED)
    private final String topicFilter;
    /**
     * 客户端
     */
    private final Mqtt3AsyncClient client;
    /**
     * 消息监听器
     */
    private final IMessageListener<T> messageListener;
    /**
     * 执行器
     */
    private final StickyThreadPoolExecutor executor;

    /**
     * 订阅 QoS
     */
    @Setter
    protected MqttQos subscribeQos = MqttQos.AT_LEAST_ONCE;
    /**
     * 订阅超时，单位秒
     */
    @Setter
    protected int subscribeTimeout = 5;
    /**
     * 是否是共享订阅
     */
    @Setter
    protected boolean sharedSubscribe;
    /**
     * 生产 QoS
     */
    @Setter
    private MqttQos produceQos = MqttQos.AT_LEAST_ONCE;
    /**
     * 发送超时，单位秒
     */
    @Setter
    private int sendTimeout = 5;

    private volatile ConsumerStatus status = ConsumerStatus.CREATE_JUST;

    /**
     * Start
     */
    @Override
    public void start() {
        switch (status) {
            case CREATE_JUST:

                // start
                doStart();

                // 订阅
                subscribe();

                // 修改状态
                status = ConsumerStatus.RUNNING;
                break;
            case RUNNING:
            case SHUTDOWN_ALREADY:
                throw new MqttClientException("The Consumer service state not OK, maybe shutdown, " + this.status);
            default:
                break;
        }
    }

    /**
     * Shutdown
     */
    @Override
    public void shutdown() {
        doShutdown();
        status = ConsumerStatus.SHUTDOWN_ALREADY;
    }

    /**
     * start
     */
    abstract void doStart();

    /**
     * 创建新消息实例
     *
     * @return 返回 消息实例
     */
    abstract T newMsgInstance();

    /**
     * 解析消息
     *
     * @param publish {@link Mqtt3Publish}
     * @param msg     消息
     */
    abstract void doParse(Mqtt3Publish publish, T msg);

    /**
     * 执行器key
     *
     * @param msg 消息
     * @return {@link String}
     */
    abstract String executorKey(T msg);

    /**
     * shutdown
     */
    void doShutdown() {

    }

    private void subscribe() {
        try {
            client.subscribeWith()
                    .topicFilter(sharedSubscribe ? MqttSharedTopicFilterImpl.of(consumerGroup, topicFilter) : MqttTopicFilter.of(topicFilter))
                    .qos(subscribeQos)
                    .callback(this::consume)
                    .send()
                    .get(subscribeTimeout, TimeUnit.SECONDS);
        } catch (Exception ex) {
            throw new MqttClientException("The Consumer service start failed. ex:" + ExceptionUtils.getStackTrace(ex));
        }
    }

    private void consume(Mqtt3Publish publish) {

        // 处理通用消息内容
        T msg = newMsgInstance();
        msg.setTopic(publish.getTopic().toString());
        msg.setQos(publish.getQos().getCode());
        msg.setPayload(publish.getPayloadAsBytes());
        msg.setConsumeAt(System.currentTimeMillis());

        // 解析消息
        doParse(publish, msg);

        // 消费消息
        executor.execute(
                executorKey(msg),
                () -> {
                    try {
                        ConsumeResult result = messageListener.consumeMessage(msg);
                        if (result.isSuccess()) {
                            if (result.isAck()) {
                                client.publishWith()
                                        .topic(result.getAckTopic())
                                        .qos(produceQos)
                                        .payload(result.getAckMessage())
                                        .send()
                                        .get(sendTimeout, TimeUnit.SECONDS);
                            }
                        } else {
                            log.info("Consume failed, topic:{}, reason:{}", msg.getTopic(), result.getErrorMsg());
                        }

                        if (log.isDebugEnabled()) {
                            log.debug("Consume finish, topic:{}, cost:{}ms", msg.getTopic(), System.currentTimeMillis() - msg.getConsumeAt());
                        }

                        if (System.currentTimeMillis() - msg.getConsumeAt() > 50) {
                            log.info("Consume delay, topic:{}, cost:{}ms", msg.getTopic(), System.currentTimeMillis() - msg.getConsumeAt());
                        }
                    } catch (Exception ex) {
                        log.error("Consume failed, topic:{}, ex:{}", msg.getTopic(), ExceptionUtils.getStackTrace(ex));
                    }
                });
    }
}
