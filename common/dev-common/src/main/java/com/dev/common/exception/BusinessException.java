package com.dev.common.exception;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 业务异常
 *
 * @author zhuyouyi
 * @date 2022年02月24日
 */
public class BusinessException extends RuntimeException {

    /**
     * code
     */
    @Getter
    private int code;
    /**
     * 消息code
     */
    @Getter
    private String msgCode;
    /**
     * 消息格式
     */
    @Getter
    private String msgFormat;
    /**
     * 消息参数
     */
    @Getter
    private Object[] msgArgs;

    private BusinessException() {
    }

    /**
     * 构造器
     *
     * @param code    code
     * @param msgCode msg code
     * @param msgArgs msg args
     */
    public BusinessException(int code, String msgCode, Object... msgArgs) {
        this.code = code;
        this.msgCode = msgCode;
        this.msgArgs = msgArgs;
    }

    /**
     * 构造器
     *
     * @param code      code
     * @param msgFormat msg format
     * @param msgArgs   msg args
     * @return {@link BusinessException}
     */
    public static BusinessException of(int code, String msgFormat, Object... msgArgs) {
        BusinessException exception = new BusinessException();
        exception.code = code;
        exception.msgFormat = msgFormat;
        exception.msgArgs = msgArgs;
        return exception;
    }

    @Override
    public String getMessage() {
        return StringUtils.isNotBlank(msgCode) ? msgCode : msgFormat.formatted(msgArgs);
    }
}
