package com.dev.common.exception.lock;

/**
 * 释放锁异常
 *
 * @author zhuyouyi
 * @date 2022年10月10日
 */
public class ReleaseLockException extends LockException {

    /**
     * 构造器
     */
    public ReleaseLockException() {
        super("release lock failed");
    }
}
