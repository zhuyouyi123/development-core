package com.dev.db.starter.autoconfigure;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * mybatis 配置
 *
 * @author zhangmingming
 */
@Configuration
@EnableTransactionManagement(proxyTargetClass = true)
@Slf4j
public class MybatisConfig implements BeanPostProcessor {

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof SqlSessionFactory){
            SqlSessionFactory sqlSessionFactory = (SqlSessionFactory) bean;
            org.apache.ibatis.session.Configuration configuration = sqlSessionFactory.getConfiguration();
            SqlLoggingInterceptor cryptoInterceptor = new SqlLoggingInterceptor();
            configuration.addInterceptor(cryptoInterceptor);
        }
        return bean;
    }
}
