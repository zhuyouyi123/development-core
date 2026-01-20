package com.dev.db.starter.autoconfigure;

import com.atomikos.icatch.jta.UserTransactionImp;
import com.atomikos.icatch.jta.UserTransactionManager;
import com.atomikos.jdbc.AtomikosDataSourceBean;
import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.dev.constants.Constants;
import com.dev.mybatis.config.MyMetaObjectHandler;
import com.dev.mybatis.plugins.CustomPaginationInnerInterceptor;
import com.dev.db.starter.properties.MysqlProperties;
import com.github.pagehelper.PageInterceptor;
import com.mysql.cj.jdbc.MysqlXADataSource;
import jakarta.transaction.TransactionManager;
import jakarta.transaction.UserTransaction;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.mapper.MapperScannerConfigurer;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanCreationException;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.BindResult;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Primary;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.jta.JtaTransactionManager;
import org.springframework.util.StringUtils;


import javax.sql.DataSource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Mysql自动配置
 *
 * @author zhuyouyi
 * @date 2022年07月18日
 */
@Slf4j
@Configuration
@EnableTransactionManagement
@ConditionalOnWebApplication
@EnableConfigurationProperties({
        MysqlProperties.class,
//        Dm8Properties.class,
//        KingBaseProperties.class
})
public class DbAutoConfiguration implements EnvironmentAware, ApplicationContextAware, BeanDefinitionRegistryPostProcessor {

    private Environment environment;
    private ApplicationContext applicationContext;

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    @Override
    public void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry registry) throws BeansException {

        BindResult<MysqlProperties> mysqlBindResult = Binder.get(environment).bind(MysqlProperties.PREFIX, MysqlProperties.class);
        if (!mysqlBindResult.isBound() || Objects.isNull(mysqlBindResult.get()) || Objects.isNull(mysqlBindResult.get().getSources())) {
            log.warn("mysql properties not found! query dm8 properties.");
        } else {
            mysqlRegistry(mysqlBindResult.get());
            return;
        }

//        BindResult<Dm8Properties> dmBindResult = Binder.get(environment).bind(Dm8Properties.PREFIX, Dm8Properties.class);
//        if (!dmBindResult.isBound() || Objects.isNull(dmBindResult.get()) || Objects.isNull(dmBindResult.get().getSources())) {
//            // throw new BeanCreationException("mysql and dm8 properties must be one defined!");
//            log.warn("dm8 properties not found! query kingbase properties.");
//        } else {
//            dmRegistry(dmBindResult.get());
//            return;
//        }
//
//        BindResult<KingBaseProperties> kingBaseBindResult = Binder.get(environment).bind(KingBaseProperties.PREFIX, KingBaseProperties.class);
//        if (!kingBaseBindResult.isBound() || Objects.isNull(kingBaseBindResult.get()) || Objects.isNull(kingBaseBindResult.get().getSources())) {
//            throw new BeanCreationException("mysql and dm8 and kingbase properties must be one defined!");
//        }
//
//        kingBaseRegistry(kingBaseBindResult.get());

    }

    private void mysqlRegistry(MysqlProperties properties) {
        Map<String, MysqlProperties.Source> sourcesMap = properties.getSources();
        sourcesMap.forEach((name, source) -> {

            try {
                // 注册DataSource
                DataSource dataSource = buildDataSource(name, source);
                ((GenericApplicationContext) applicationContext).registerBean(
                        name + "DataSource", DataSource.class, () -> dataSource);

                // 注册SqlSessionFactory
                SqlSessionFactory sqlSessionFactory = buildSqlSessionFactory(dataSource, source.getMapperXmlLocations(), DbType.MYSQL);
                ((GenericApplicationContext) applicationContext).registerBean(
                        name + "SqlSessionFactory", SqlSessionFactory.class, () -> sqlSessionFactory);

                // 注册SqlSessionTemplate
                SqlSessionTemplate sqlSessionTemplate = new SqlSessionTemplate(sqlSessionFactory);
                ((GenericApplicationContext) applicationContext).registerBean(
                        name + "SqlSessionTemplate", SqlSessionTemplate.class, () -> sqlSessionTemplate);

                // 注册MapperScannerConfigurer
                MapperScannerConfigurer mapperScannerConfigurer = buildMapperScannerConfigurer(name, source.getMapperClassPackages());
                ((GenericApplicationContext) applicationContext).registerBean(
                        name + "MapperScannerConfigurer", MapperScannerConfigurer.class, () -> mapperScannerConfigurer);
            } catch (Exception e) {
                log.error("{} dataSource register failed! ex:{}", name, e);
                throw new BeanCreationException(name + " dataSource register failed!");
            }
        });
    }

//    private void dmRegistry(Dm8Properties properties) {
//        Map<String, Dm8Properties.Source> sourcesMap = properties.getSources();
//        sourcesMap.forEach((name, source) -> {
//
//            try {
//                // 注册DataSource
//                DataSource dataSource = buildDataSource(name, source);
//                ((GenericApplicationContext) applicationContext).registerBean(
//                        name + "DataSource", DataSource.class, () -> dataSource);
//
//                // 注册SqlSessionFactory
//                SqlSessionFactory sqlSessionFactory = buildSqlSessionFactory(dataSource, source.getMapperXmlLocations(), DbType.DM);
//                ((GenericApplicationContext) applicationContext).registerBean(
//                        name + "SqlSessionFactory", SqlSessionFactory.class, () -> sqlSessionFactory);
//
//                // 注册SqlSessionTemplate
//                SqlSessionTemplate sqlSessionTemplate = new SqlSessionTemplate(sqlSessionFactory);
//                ((GenericApplicationContext) applicationContext).registerBean(
//                        name + "SqlSessionTemplate", SqlSessionTemplate.class, () -> sqlSessionTemplate);
//
//                // 注册MapperScannerConfigurer
//                MapperScannerConfigurer mapperScannerConfigurer = buildMapperScannerConfigurer(name, source.getMapperClassPackages());
//                ((GenericApplicationContext) applicationContext).registerBean(
//                        name + "MapperScannerConfigurer", MapperScannerConfigurer.class, () -> mapperScannerConfigurer);
//            } catch (Exception e) {
//                log.error("{} dataSource register failed! ex:{}", name, e);
//                throw new BeanCreationException(name + " dataSource register failed!");
//            }
//        });
//    }

//    private void kingBaseRegistry(KingBaseProperties properties) {
//        Map<String, KingBaseProperties.Source> sourcesMap = properties.getSources();
//        sourcesMap.forEach((name, source) -> {
//            try {
//                // 注册DataSource
//                DataSource dataSource = buildDataSource(name, source);
//                ((GenericApplicationContext) applicationContext).registerBean(
//                        name + "DataSource", DataSource.class, () -> dataSource);
//
//                // 注册SqlSessionFactory
//                SqlSessionFactory sqlSessionFactory = buildSqlSessionFactory(dataSource, source.getMapperXmlLocations(), DbType.KINGBASE_ES);
//                ((GenericApplicationContext) applicationContext).registerBean(
//                        name + "SqlSessionFactory", SqlSessionFactory.class, () -> sqlSessionFactory);
//
//                // 注册SqlSessionTemplate
//                SqlSessionTemplate sqlSessionTemplate = new SqlSessionTemplate(sqlSessionFactory);
//                ((GenericApplicationContext) applicationContext).registerBean(
//                        name + "SqlSessionTemplate", SqlSessionTemplate.class, () -> sqlSessionTemplate);
//
//                // 注册MapperScannerConfigurer
//                MapperScannerConfigurer mapperScannerConfigurer = buildMapperScannerConfigurer(name, source.getMapperClassPackages());
//                ((GenericApplicationContext) applicationContext).registerBean(
//                        name + "MapperScannerConfigurer", MapperScannerConfigurer.class, () -> mapperScannerConfigurer);
//            } catch (Exception e) {
//                log.error("{} dataSource register failed! ex:{}", name, e);
//                throw new BeanCreationException(name + " dataSource register failed!");
//            }
//        });
//    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {

    }

    /**
     * 注册UserTransaction
     *
     * @return {@link UserTransaction}
     * @throws Throwable throwable
     */
    @Bean(name = "userTransaction")
    public UserTransaction userTransaction() throws Throwable {
        UserTransactionImp userTransactionImp = new UserTransactionImp();
        userTransactionImp.setTransactionTimeout(10000);
        return userTransactionImp;
    }

    /**
     * 注册TransactionManager
     *
     * @return {@link TransactionManager}
     */
    @Bean(name = "atomikosTransactionManager")
    public TransactionManager atomikosTransactionManager() {
        UserTransactionManager userTransactionManager = new UserTransactionManager();
        userTransactionManager.setForceShutdown(false);
        return userTransactionManager;
    }

    /**
     * 注册TransactionManager
     *
     * @return {@link TransactionManager}
     * @throws Throwable throwable
     */
    @Primary
    @Bean(name = Constants.BEAN_NAME_MYSQL_TRANSACTION_MANAGER)
    @DependsOn({"userTransaction", "atomikosTransactionManager"})
    public PlatformTransactionManager transactionManager() throws Throwable {
        return new JtaTransactionManager(userTransaction(), atomikosTransactionManager());
    }

    private DataSource buildDataSource(String sourceName, MysqlProperties.Source source) {
        MysqlXADataSource xaDataSource = new MysqlXADataSource();
        xaDataSource.setUrl(source.getUrl());
        xaDataSource.setPassword(source.getPassword());
        xaDataSource.setUser(source.getUsername());

        AtomikosDataSourceBean dataSourceBean = new AtomikosDataSourceBean();
        dataSourceBean.setXaDataSource(xaDataSource);
        dataSourceBean.setMinPoolSize(source.getMinIdle());
        dataSourceBean.setMaxPoolSize(source.getMaxActive());
        dataSourceBean.setBorrowConnectionTimeout(source.getMaxWait());
        dataSourceBean.setMaxIdleTime(source.getMinEvictableIdleTimeMillis());
        dataSourceBean.setMaxLifetime(source.getTimeBetweenEvictionRunsMillis());
        dataSourceBean.setXaDataSourceClassName(source.getDriverClassName());
        dataSourceBean.setTestQuery("SELECT 1 FROM DUAL");
        dataSourceBean.setUniqueResourceName(sourceName + "XaDataSource");

        log.info("{} xaDataSource connection pool is configured correctly!", sourceName);

        return dataSourceBean;
    }


    public SqlSessionFactory buildSqlSessionFactory(DataSource dataSource, String mapperXmlLocations, DbType dbType) throws Exception {

        if (StringUtils.isEmpty(mapperXmlLocations)) {
            throw new ApplicationContextException("mapperXmlLocations must be defined!");
        }

        MybatisSqlSessionFactoryBean sessionFactoryBean = new MybatisSqlSessionFactoryBean();
        sessionFactoryBean.setDataSource(dataSource);
        sessionFactoryBean.setConfigLocation(new ClassPathResource("mybatis-config.xml"));

        // 配置自定义的元对象处理器
        sessionFactoryBean.setGlobalConfig(new GlobalConfig().setMetaObjectHandler(new MyMetaObjectHandler()));

        Properties factoryProperties = new Properties();
        factoryProperties.setProperty("dbType", dbType.getDb());
        sessionFactoryBean.setConfigurationProperties(factoryProperties);

        // Mybatis-plus分页插件
        MybatisPlusInterceptor mybatisPlusInterceptor = new MybatisPlusInterceptor();
        mybatisPlusInterceptor.addInnerInterceptor(new CustomPaginationInnerInterceptor());

        // PageHelper分页插件
        PageInterceptor pageInterceptor = new PageInterceptor();
        Properties properties = new Properties();
        // 启用合理化时，如果pageNum<1会查询第一页，如果pageNum>pages会查询最后一页
        properties.setProperty("reasonable", "true");
        if (dbType == DbType.KINGBASE_ES) {
            // 这里用这个可能有问题 先用差不多的postgresql
            // properties.setProperty("helperDialect", "kingbase8");
            properties.setProperty("helperDialect", "postgresql");
        }
        pageInterceptor.setProperties(properties);

        sessionFactoryBean.setPlugins(mybatisPlusInterceptor, pageInterceptor);

        List<Resource> mapperLocations = new ArrayList<>();

        String[] mapperLocationPatterns = StringUtils.tokenizeToStringArray(
                mapperXmlLocations, ConfigurableApplicationContext.CONFIG_LOCATION_DELIMITERS);
        for (String locationPattern : mapperLocationPatterns) {
            mapperLocations.addAll(Arrays.stream((new PathMatchingResourcePatternResolver())
                    .getResources(locationPattern)).collect(Collectors.toList()));
        }

        Resource[] mapperLocationArr = new Resource[mapperLocations.size()];
        sessionFactoryBean.setMapperLocations(mapperLocations.toArray(mapperLocationArr));
        return sessionFactoryBean.getObject();
    }

    public MapperScannerConfigurer buildMapperScannerConfigurer(String sourceName, String mapperClassPackages) {
        MapperScannerConfigurer configurer = new MapperScannerConfigurer();
        configurer.setSqlSessionFactoryBeanName(sourceName + "SqlSessionFactory");
        if (StringUtils.isEmpty(mapperClassPackages)) {
            throw new ApplicationContextException("mapperClassPackages must be defined!");
        } else {
            configurer.setBasePackage(mapperClassPackages);
            return configurer;
        }
    }
}
