package com.dev.web.exception.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

/**
 * 国际化错误消息工具类
 *
 * @author zhuyouyi
 * @date 2022年03月03日
 */
@Slf4j
@Component
public class I18nErrMsgUtils {

    private static MessageSource messageSource;

    public I18nErrMsgUtils(MessageSource messageSource) {
        I18nErrMsgUtils.messageSource = messageSource;
    }

    /**
     * 获取国际化值
     *
     * @param code code
     * @param args args
     * @return {@link String}
     */
    public static String get(String code, Object... args) {
        return messageSource.getMessage(code, args, code, LocaleContextHolder.getLocale());
    }

    /**
     * 获取国际化值
     *
     * @param code           code
     * @param defaultMessage 默认消息
     * @param args           args
     * @return {@link String}
     */
    public static String getOrDefault(String code, String defaultMessage, Object... args) {
        return messageSource.getMessage(code, args, defaultMessage, LocaleContextHolder.getLocale());
    }

}
