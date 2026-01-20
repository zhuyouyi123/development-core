package com.dev.common.stickythread;


import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.FutureTask;

@Slf4j
public class CallbackFutureTask<T> extends FutureTask<T> {

    private final TaskCallback<T> callback;
    private long submitTime = 0L;
    //原始任务， runnable or callable
    private final Object originalTask;
    private long startTime = 0;
    //已重试次数
    private int retriedCount = 0;

    private final StickyThreadPoolExecutor stickyThreadPoolExecutor;
    private final ExecutorService executorService;

    public CallbackFutureTask(Runnable runnable, TaskCallback<T> callback, StickyThreadPoolExecutor stickyThreadPoolExecutor, ExecutorService executorService) {
        super(runnable, null);
        this.callback = callback;
        submitTime = System.currentTimeMillis();
        originalTask = runnable;
        this.stickyThreadPoolExecutor = stickyThreadPoolExecutor;
        this.executorService = executorService;
    }

    public CallbackFutureTask(Callable<T> callable, TaskCallback<T> callback, StickyThreadPoolExecutor stickyThreadPoolExecutor, ExecutorService executorService){
        super(callable);
        this.callback = callback;
        submitTime = System.currentTimeMillis();
        originalTask = callable;
        this.stickyThreadPoolExecutor = stickyThreadPoolExecutor;
        this.executorService = executorService;
    }

    @Override
    public void run() {
        this.startTime = System.currentTimeMillis();
        super.run();
    }

    @Override
    protected void done() {
        long now = System.currentTimeMillis();
        Throwable cause;
        try {
            T result = get();
            if(this.callback != null){
                this.callback.success(result);
            }
//            log.info("任务执行成功耗时, wait={}, cost={}, task={}", startTime - submitTime, now - submitTime, this.originalTask);
            //上报执行时间
            this.stickyThreadPoolExecutor.reportDone(this, this.executorService, startTime - submitTime, now - startTime);
            return;
        }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            log.error("任务线程中断 cost={}, task={}", now - submitTime, this.originalTask);
            return;
        }
        catch (ExecutionException ex) {
            cause = ex.getCause();
            if (cause == null) {
                cause = ex;
            }
            log.error("任务执行错误 cost={}, task={}", now - submitTime, this.originalTask, ex);
        }
        catch (Throwable ex) {
            cause = ex;
            log.error("任务执行错误 cost={}, task={}", now - submitTime, this.originalTask, ex);
        }
        this.stickyThreadPoolExecutor.reportException(this, this.executorService, cause);
        if(this.callback != null){
            this.callback.failure(cause);
        }
    }

    public int getRetriedCount() {
        return retriedCount;
    }

    public void increaseRetriedCount(){
        this.retriedCount++;
    }
}
