package com.dev.context.helper;

import org.springframework.context.ApplicationContext;

/**
 * spring上下文工具类
 */
public class ContextHelper {

    private static ApplicationContext context;

    /**
     * 设置上下文
     *
     * @param mContext {@link ApplicationContext}
     */
    public static void setContext(ApplicationContext mContext) {
        context = mContext;
    }

    /**
     * 获取context
     *
     * @return {@link ApplicationContext}
     */
    public static ApplicationContext context() {
        return context;
    }


    /**
     * 获取spring bean
     *
     * @param clazz clazz
     * @param <T>   泛型
     * @return T
     */
    public static <T> T getBean(Class<T> clazz) {
        return context().getBean(clazz);
    }

    /**
     * 获取spring bean
     *
     * @param beanName beanName
     * @param clazz    clazz
     * @param <T>      泛型
     * @return T
     */
    public static <T> T getBean(String beanName, Class<T> clazz) {
        return context().getBean(beanName, clazz);
    }

    /**
     * 获取环境变量
     *
     * @param key key
     * @return 返回值 string
     */
    public static String getString(String key) {
        return context().getEnvironment().getProperty(key);
    }
}
