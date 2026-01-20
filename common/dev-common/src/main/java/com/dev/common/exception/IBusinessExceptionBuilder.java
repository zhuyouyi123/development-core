package com.dev.common.exception;

/**
 * 业务异常构造器
 *
 * @author zhuyouyi
 * @date 2022年02月24日
 */
public interface IBusinessExceptionBuilder {

    /**
     * 构造
     *
     * @param formatArgs 格式化参数
     * @return {@link BusinessException}
     */
    BusinessException build(Object... formatArgs);
}
