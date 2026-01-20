package com.dev.mqtt.client.starter.autoconfigure;

import com.dev.common.stickythread.StickyThreadPoolExecutor;
import com.dev.common.utils.LocalHostHelper;
import com.dev.mqtt.client.enums.MqttClientTypeEnum;
import com.dev.mqtt.client.exception.MqttClientException;
import com.dev.mqtt.client.manager.MqttClientManager;
import com.dev.mqtt.client.starter.constants.MqttConstants;
import com.dev.mqtt.client.starter.constants.enums.MqttDeploymentModeEnum;
import com.dev.mqtt.client.starter.core.MqttTemplate;
import com.dev.mqtt.client.starter.properties.*;
import com.hivemq.client.internal.mqtt.datatypes.MqttUserPropertiesImpl;
import com.hivemq.client.internal.mqtt.datatypes.MqttUtf8StringImpl;
import com.hivemq.client.internal.mqtt.message.auth.MqttSimpleAuth;
import com.hivemq.client.internal.mqtt.message.auth.mqtt3.Mqtt3SimpleAuthView;
import com.hivemq.client.internal.mqtt.message.connect.MqttConnect;
import com.hivemq.client.internal.mqtt.message.connect.MqttConnectRestrictions;
import com.hivemq.client.internal.mqtt.message.connect.mqtt3.Mqtt3ConnectView;
import com.hivemq.client.mqtt.mqtt3.Mqtt3AsyncClient;
import com.hivemq.client.mqtt.mqtt3.Mqtt3Client;
import com.hivemq.client.mqtt.mqtt3.message.connect.Mqtt3Connect;
import com.hivemq.client.mqtt.mqtt3.message.connect.connack.Mqtt3ConnAck;
import com.hivemq.client.mqtt.mqtt3.message.connect.connack.Mqtt3ConnAckReturnCode;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;

import java.nio.ByteBuffer;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * Mqtt自动配置
 *
 * @author zhuyouyi
 * @date 2021年05月12日
 */
@Slf4j
@Configuration
@ConditionalOnWebApplication
@EnableConfigurationProperties({
        MqttEmqxProperties.class,
        MqttStateProperties.class,
        MqttConsumerProperties.class,
        MqttProducerProperties.class,
        MqttRegistrationProperties.class
})
@Import({MqttListenerContainerConfiguration.class})
public class MqttAutoConfiguration {

    @Autowired
    private Environment environment;
    @Autowired
    private MqttEmqxProperties emqxProperties;
    @Autowired
    private MqttConsumerProperties consumerProperties;
    @Autowired
    private MqttProducerProperties producerProperties;
    @Autowired
    private MqttRegistrationProperties registrationProperties;

    @PostConstruct
    public void checkProperties() {
        Boolean enabled = environment.getProperty(MqttStateProperties.ENABLED, Boolean.class);
        if (enabled == null || !enabled) {
            log.warn("The necessary spring property 'mqtt.state.enabled' is not defined or not enabled, all mqtt beans creation are skipped!");
            return;
        }
        String deploymentMode = environment.getProperty(MqttStateProperties.DEPLOYMENT_MODE, String.class);
        if (StringUtils.isBlank(deploymentMode)
                || null == MqttDeploymentModeEnum.getByTag(deploymentMode)) {
            throw new IllegalArgumentException("The necessary spring property 'mqtt.state.deployment-mode' is illegal, e.g. standalone/cluster");
        }
    }

    /**
     * 注册MqttClientManager
     *
     * @return {@link MqttClientManager}
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(MqttStateProperties.ENABLED)
    public MqttClientManager mqttClientManager() {

        MqttClientManager manager = new MqttClientManager();

        tryRegisterMqttClient(MqttClientTypeEnum.BUSINESS, emqxProperties.getBroker(), manager);

        if (registrationProperties.isEnabled()) {
            tryRegisterMqttClient(MqttClientTypeEnum.REGISTRATION, registrationProperties.getBroker(), manager);
        }

        return manager;
    }

    /**
     * 注册消费粘滞线程池
     *
     * @return {@link MqttTemplate}
     */
    @Bean(name = "mqttConsumeExecutor", destroyMethod = "shutdown")
    @ConditionalOnProperty(MqttStateProperties.ENABLED)
    public StickyThreadPoolExecutor mqttConsumeExecutor() {
        return new StickyThreadPoolExecutor(
                consumerProperties.getWorkerCount(), "mqtt-consume-thread-", consumerProperties.getWorkerQueueSize(),
                new StickyThreadPoolExecutor.DiscardOldestAndLogRejectHandler());
    }

    /**
     * 注册生产粘滞线程池
     *
     * @return {@link MqttTemplate}
     */
    @Bean(name = "mqttProduceExecutor", destroyMethod = "shutdown")
    @ConditionalOnProperty(MqttStateProperties.ENABLED)
    public StickyThreadPoolExecutor mqttProduceExecutor() {
        return new StickyThreadPoolExecutor(
                producerProperties.getWorkerCount(), "mqtt-produce-thread-", producerProperties.getWorkerQueueSize(),
                new StickyThreadPoolExecutor.DiscardOldestAndLogRejectHandler());
    }

    /**
     * 注册MqttTemplate
     *
     * @return {@link MqttTemplate}
     */
    @DependsOn({"mqttClientManager", "mqttProduceExecutor"})
    @Bean(name = MqttConstants.MQTT_TEMPLATE_NAME)
    @ConditionalOnProperty({MqttStateProperties.ENABLED})
    public MqttTemplate mqttTemplate() {
        return new MqttTemplate(mqttClientManager().get(MqttClientTypeEnum.BUSINESS), producerProperties, mqttProduceExecutor());
    }

    /**
     * 注册注册MqttTemplate
     *
     * @return {@link MqttTemplate}
     */
    @DependsOn({"mqttClientManager", "mqttProduceExecutor"})
    @Bean(name = MqttConstants.REGISTRATION_MQTT_TEMPLATE_NAME)
    @ConditionalOnProperty({MqttStateProperties.ENABLED, MqttRegistrationProperties.ENABLED})
    public MqttTemplate registrationMqttTemplate() {
        return new MqttTemplate(mqttClientManager().get(MqttClientTypeEnum.REGISTRATION), producerProperties, mqttProduceExecutor());
    }

    private void tryRegisterMqttClient(MqttClientTypeEnum typeEnum, EmqxBroker broker, MqttClientManager manager) {

        if (Objects.isNull(broker)) {
            log.info("{} emqx broker is not defined", typeEnum);
            return;
        }

        long start = System.currentTimeMillis();

        StringBuilder clientIdSb = new StringBuilder();
        clientIdSb.append(consumerProperties.getGroup()).append("_").append(LocalHostHelper.instance().getLocalIp());
        if (broker.isCleanStart()) {
            clientIdSb.append("_").append(String.format("%03d", new Random().nextInt(1000)));
        }
        String clientId = clientIdSb.toString();

        // 1. 创建客户端
        Mqtt3AsyncClient client = Mqtt3Client.builder()
                .identifier(clientId)
                .serverHost(broker.getHost())
                .serverPort(broker.getPort())
                .automaticReconnectWithDefaultConfig()
                .addConnectedListener(context -> {
                    log.info("{} emqx broker connected, host:{}, port:{}, time:{}",
                            typeEnum, broker.getHost(), broker.getPort(), System.currentTimeMillis() - start);
                })
                .addDisconnectedListener(context -> {
                    log.warn("{} emqx broker disconnected, host:{}, port:{}, reason:{}",
                            typeEnum, broker.getHost(), broker.getPort(), ExceptionUtils.getStackTrace(context.getCause()));
                })
                .simpleAuth(Mqtt3SimpleAuthView.of(new MqttSimpleAuth(MqttUtf8StringImpl.of(broker.getUsername()), ByteBuffer.wrap(broker.getPassword().getBytes()))))
                .buildAsync();

        // 2. 连接
        try {
            Mqtt3ConnAck ack = client.connect(buildMqttConnect(broker)).get(broker.getConnectTimeout(), TimeUnit.SECONDS);

            if (ack.getReturnCode() != Mqtt3ConnAckReturnCode.SUCCESS) {
                throw new MqttClientException(String.format(
                        "%s emqx broker connect failed, host:%s, port:%s, reason:%s", typeEnum, broker.getHost(), broker.getPort(), ack.getReturnCode()));
            }
        } catch (Exception ex) {
            throw new MqttClientException(String.format(
                    "%s emqx broker connect failed, host:%s, port:%s, reason:%s", typeEnum, broker.getHost(), broker.getPort(), ExceptionUtils.getStackTrace(ex)));
        }

        // 3. 注册连接
        manager.register(typeEnum, client);
    }

    private Mqtt3Connect buildMqttConnect(EmqxBroker broker) {
        return Mqtt3ConnectView.of(new MqttConnect(
                broker.getKeepAlive(),
                broker.isCleanStart(),
                broker.getSessionExpiryInterval(),
                MqttConnectRestrictions.DEFAULT,
                new MqttSimpleAuth(MqttUtf8StringImpl.of(broker.getUsername()), ByteBuffer.wrap(broker.getPassword().getBytes())),
                null,
                null,
                MqttUserPropertiesImpl.NO_USER_PROPERTIES));
    }

}
