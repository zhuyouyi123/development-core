package com.dev.common.exception.lock;

/**
 * 锁异常
 *
 * @author zhuyouyi
 * @date 2022年10月09日
 */
public class LockException extends RuntimeException {

    /**
     * 构造器
     *
     * @param message 消息
     */
    public LockException(String message) {
        super(message);
    }
}
