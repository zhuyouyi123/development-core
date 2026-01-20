package com.dev.mqtt.client.starter.autoconfigure;

import com.dev.common.stickythread.StickyThreadPoolExecutor;
import com.dev.mqtt.client.manager.MqttClientManager;
import com.dev.mqtt.client.starter.annotation.MqttMessageListener;
import com.dev.mqtt.client.starter.constants.MqttConstants;
import com.dev.mqtt.client.starter.constants.enums.MqttDeploymentModeEnum;
import com.dev.mqtt.client.starter.core.MqttListener;
import com.dev.mqtt.client.starter.properties.MqttConsumerProperties;
import com.dev.mqtt.client.starter.properties.MqttProducerProperties;
import com.dev.mqtt.client.starter.properties.MqttStateProperties;
import com.dev.mqtt.client.starter.support.DefaultMqttListenerContainer;
import com.dev.mqtt.client.starter.support.MqttListenerContainer;
import com.hivemq.client.mqtt.datatypes.MqttQos;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.aop.scope.ScopedProxyUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.lang.NonNull;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Mqtt监听容器配置
 *
 * @author zhuyouyi
 * @date 2021年05月27日
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
@ConditionalOnProperty(MqttStateProperties.ENABLED)
public class MqttListenerContainerConfiguration implements ApplicationContextAware, SmartInitializingSingleton {

    private ApplicationContext applicationContext;

    private final AtomicLong counter = new AtomicLong(0);

    private final StandardEnvironment environment;
    private final MqttConsumerProperties consumerProperties;
    private final MqttStateProperties stateProperties;
    private final MqttClientManager clientManager;
    private final MqttProducerProperties producerProperties;
    private final StickyThreadPoolExecutor mqttConsumeExecutor;

    @Override
    public void setApplicationContext(@NonNull ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    @Override
    public void afterSingletonsInstantiated() {
        // mqtt状态是否可用
        if (stateProperties.isEnabled()) {
            applicationContext.getBeansWithAnnotation(MqttMessageListener.class)
                    .entrySet()
                    .stream()
                    .filter(entry -> !ScopedProxyUtils.isScopedTarget(entry.getKey()))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue))
                    .forEach(this::registerContainer);
        }
    }

    private void registerContainer(String beanName, Object bean) {

        Class<?> clazz = AopProxyUtils.ultimateTargetClass(bean);

        MqttMessageListener annotation = clazz.getAnnotation(MqttMessageListener.class);

        // 客户端不存在，则不注册
        if (!clientManager.exists(annotation.clientType())) {
            log.info("{} client not exist, not reject bean {}, topic:{}",
                    annotation.clientType(), beanName, annotation.topicFilter());
            return;
        }

        String containerBeanName = String.format("%s_%s", MqttMessageListener.class.getName(), counter.incrementAndGet());

        GenericApplicationContext genericApplicationContext = (GenericApplicationContext) applicationContext;

        genericApplicationContext.registerBean(containerBeanName, MqttListenerContainer.class,
                () -> createMqttListenerContainer(bean, annotation));
        DefaultMqttListenerContainer container = genericApplicationContext.getBean(containerBeanName, DefaultMqttListenerContainer.class);
        if (!container.isRunning()) {
            try {
                container.start();
            } catch (Exception e) {
                log.error("Started container failed. {}", container, e);
                throw new RuntimeException(e);
            }
        }

        log.info("Register mqtt listener to container, listenerBeanName:{}, containerBeanName:{}, topic:{}",
                beanName, containerBeanName, annotation.topicFilter());
    }

    private DefaultMqttListenerContainer createMqttListenerContainer(Object bean, MqttMessageListener annotation) {

        DefaultMqttListenerContainer container = new DefaultMqttListenerContainer();
        container.setConsumerGroup(consumerProperties.getGroup());
        container.setTopicFilter(environment.resolvePlaceholders(annotation.topicFilter()));
        container.setSubscribeQos(annotation.qos());
        container.setClientType(annotation.clientType());
        container.setSubscribeTimeout(consumerProperties.getSubscribeTimeout());
        // 当前是集群模式并且支持可共享订阅
        container.setSharedSubscribe(stateProperties.getDeploymentMode().equals(MqttDeploymentModeEnum.CLUSTER.getTag()) && annotation.shareable());
        container.setMqttListener((MqttListener) bean);
        container.setClient(clientManager.get(annotation.clientType()));
        container.setExecutor(mqttConsumeExecutor);
        container.setProduceQos(Optional.ofNullable(MqttQos.fromCode(producerProperties.getQos())).orElse(MqttConstants.DEFAULT_PRODUCE_QOS));
        container.setSendTimeout(producerProperties.getSendTimeout());

        return container;
    }

}
