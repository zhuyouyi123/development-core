package com.dev.common.exception.lock;

/**
 * 获取锁异常
 *
 * @author zhuyouyi
 * @date 2022年10月10日
 */
public class AcquireLockException extends LockException {

    /**
     * 构造器
     */
    public AcquireLockException() {
        super("acquire lock failed");
    }
}
