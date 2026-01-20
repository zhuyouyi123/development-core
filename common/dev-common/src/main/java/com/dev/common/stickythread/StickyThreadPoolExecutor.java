package com.dev.common.stickythread;

import com.dev.common.utils.DateUtil;
import com.google.common.util.concurrent.Uninterruptibles;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 *  绑定线程的顺序的线程池，在执行任务的时候，需要保证每个mac的任务按顺序执行，因此需要把mac绑定到一个固定的线程
 * @date 2021/4/7 9:30
 */
@Slf4j
public class StickyThreadPoolExecutor {

    private static final Logger statisticsLogger = LoggerFactory.getLogger("com.dev.statistic");

    public static List<StickyThreadPoolExecutor> allThreadPools = new CopyOnWriteArrayList<>();

    private final ThreadPoolExecutor[] threadPoolExecutors;
    private String threadPoolName;

    private final ThreadPoolTimeMonitor threadPoolTimeMonitor = new ThreadPoolTimeMonitor();
    private final ThreadPoolStatisticsMonitor summaryMonitor;
    private final ThreadPoolStatisticsMonitor periodMonitor;

    private StickyThreadChooser stickyThreadChooser = new MurMurHash3StickyThreadChooser();

    private static final String LS = System.getProperty("line.separator");
    private final Map<ExecutorService, AtomicLong> threadPoolExecutorWorkTimeMap = new ConcurrentHashMap<>();
    private final Map<ExecutorService, AtomicLong> threadPoolExecutorWorkCountMap = new ConcurrentHashMap<>();

    private static final ScheduledThreadPoolExecutor REPORT_TASK_THREAD_POOL = new ScheduledThreadPoolExecutor(1, new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r);
            t.setDaemon(true);
            t.setName("sticky-thread-pool-report");
            return t;
        }
    });

    static {
        REPORT_TASK_THREAD_POOL.scheduleAtFixedRate(() -> {
            for (StickyThreadPoolExecutor stickyThreadPool : StickyThreadPoolExecutor.allThreadPools) {
                statisticsLogger.info("{}", stickyThreadPool.status());
            }
        }, 60, 30, TimeUnit.SECONDS);
    }

    /**
     *  默认拒绝策略：Abort
     * @param threadSize 多少个线程
     * @param threadNamePrefix
     * @param queueSizePerThread  每个线程对应的队列大小
     */
    public StickyThreadPoolExecutor(int threadSize, String threadNamePrefix, int queueSizePerThread){
        this(threadSize, queueSizePerThread, threadNamePrefix, new StickyThreadFactory(threadNamePrefix), new AbortAndLogRejectHandler());
        this.threadPoolName = threadNamePrefix;
    }

    public StickyThreadPoolExecutor(int threadSize, String threadNamePrefix, int queueSizePerThread, RejectedExecutionHandler rejectedExecutionHandler){
        this(threadSize, queueSizePerThread, threadNamePrefix, new StickyThreadFactory(threadNamePrefix), rejectedExecutionHandler);
        this.threadPoolName = threadNamePrefix;
    }

    public StickyThreadPoolExecutor(int threadSize, int queueSizePerThread, String threadPoolName, ThreadFactory threadFactory, RejectedExecutionHandler rejectedExecutionHandler){
        threadPoolExecutors = new ThreadPoolExecutor[threadSize];
        for (int i = 0; i < threadSize; i++) {
            //每个内部线程池要有自己的queue
            threadPoolExecutors[i] = new ThreadPoolExecutor(1, 1, 1, TimeUnit.DAYS, new ArrayBlockingQueue<>(queueSizePerThread), threadFactory, rejectedExecutionHandler);
            threadPoolExecutorWorkTimeMap.put(threadPoolExecutors[i], new AtomicLong());
            threadPoolExecutorWorkCountMap.put(threadPoolExecutors[i], new AtomicLong());
        }
        this.threadPoolName = threadPoolName;
        this.summaryMonitor = new ThreadPoolStatisticsMonitor();
        this.periodMonitor = new ThreadPoolStatisticsMonitor();
        allThreadPools.add(this);
    }

    protected ExecutorService chooseExecutor(String key) {
        return this.stickyThreadChooser.choose(this.threadPoolExecutors, key);
    }

    public void execute(String key, Runnable runnable){
        this.execute(key, runnable, null);
    }

    /**
     * 执行
     * @param threadIndex 线程序号
     * @param runnable {@link Runnable}
     */
    public void execute(int threadIndex, Runnable runnable){
        ExecutorService executorService = threadPoolExecutors[threadIndex];
        CallbackFutureTask<Void> futureTask = new CallbackFutureTask<>(runnable, null, this, executorService);
        executorService.execute(futureTask);
        this.taskSubmitted();
    }

    /**
     * @param key
     * @param runnable
     * @param taskCallback 回调是在线程池中线程执行的，因此回调执行最好不要太耗时
     */
    public void execute(String key, Runnable runnable, TaskCallback<Void> taskCallback) {
        ExecutorService executorService = chooseExecutor(key);
        CallbackFutureTask<Void> futureTask = new CallbackFutureTask<>(runnable, taskCallback, this, executorService);
        executorService.execute(futureTask);
        this.taskSubmitted(executorService, key, futureTask);
    }

    public <T> void execute(String key, Callable<T> callable, TaskCallback<T> taskCallback) {
        ExecutorService executorService = chooseExecutor(key);
        CallbackFutureTask<T> futureTask = new CallbackFutureTask<>(callable, taskCallback, this, executorService);
        executorService.execute(futureTask);
        this.taskSubmitted(executorService, key, futureTask);
    }

    /**
     *
     * @param key
     * @param callable
     * @param <T>
     * @return 虽然返回future，但是不建议通过future拿到结果，因为future.get()是阻塞的，应该通过callback获取结果
     */
    public <T> Future<T> submit(String key, Callable<T> callable){
        return this.submit(key, callable, null);
    }

    /**
     *
     * @param key
     * @param callable
     * @param taskCallback 回调是在线程池中线程执行的，因此回调执行最好不要太耗时
     * @param <T>
     * @return 虽然返回future，但是不建议通过future拿到结果，因为future.get()是阻塞的，应该通过callback获取结果
     */
    public <T> Future<T> submit(String key, Callable<T> callable, TaskCallback<T> taskCallback){
        ExecutorService executorService = chooseExecutor(key);
        CallbackFutureTask<T> futureTask = new CallbackFutureTask<>(callable, taskCallback, this, executorService);
        Future<T> future = (Future<T>) executorService.submit(futureTask);
        this.taskSubmitted(executorService, key, futureTask);
        return future;
    }

    public long getTotalTaskCount(){
        int total = 0;
        for (ThreadPoolExecutor threadPoolExecutor : this.threadPoolExecutors) {
            total += threadPoolExecutor.getTaskCount();
        }
        return total;
    }

    /**
     * 所有内部线程池使用的拒绝策略是一样的
     * @return
     */
    public MyRejectedExecutionHandler getRejectedExecutionHandler(){
        return (MyRejectedExecutionHandler) threadPoolExecutors[0].getRejectedExecutionHandler();
    }

    public long getRejectTaskCount(){
        return this.getRejectedExecutionHandler().getRejectedCount();
    }

    public long getDiscardedTaskCount(){
        return this.getRejectedExecutionHandler().getDiscardedCount();
    }

    public long getCompletedTaskCount(){
        long total = 0;
        for (ThreadPoolExecutor threadPoolExecutor : this.threadPoolExecutors) {
            total += threadPoolExecutor.getCompletedTaskCount();
        }
        return total;
    }

    public long getActiveTaskCount(){
        long total = 0;
        for (ThreadPoolExecutor threadPoolExecutor : this.threadPoolExecutors) {
            total += threadPoolExecutor.getActiveCount();
        }
        return total;
    }

    public long getQueueingTaskCount(){
        long total = 0;
        for (ThreadPoolExecutor threadPoolExecutor : this.threadPoolExecutors) {
            total += threadPoolExecutor.getQueue().size();
        }
        return total;
    }

    public String status(){
        return this.status(true, true);
    }

    public String status(boolean clear, boolean showDetails){
        StringBuilder sb = new StringBuilder(1024);
        sb.append("粘滞线程池统计:").append(this.threadPoolName).append(", 线程池已运行").append(DateUtil.toHuman(System.currentTimeMillis() - this.summaryMonitor.getStartTime())).append(LS);
        sb.append("总体信息(不清空):").append("thread count = ").append(this.threadPoolExecutors.length)
                .append(", reject handler = ").append(this.threadPoolExecutors[0].getRejectedExecutionHandler().getClass().getSimpleName())
                .append(", reject count = ").append(this.getRejectTaskCount())
                .append(", 丢弃任务数=").append(this.getDiscardedTaskCount()).append(", ")
                .append(this.summaryMonitor.status())
                .append(LS);
        if(this.summaryMonitor.getExceptionCount().get() > 0){
            sb.append(", 发生异常的任务数=").append(this.summaryMonitor.getExceptionCount().get()).append(", 最近X条异常信息=").append(this.summaryMonitor.getLatestException().toString()).append(LS);
        }
        sb.append("分时信息(清空):分时区间").append(System.currentTimeMillis() - this.periodMonitor.getStartTime()).append("ms").append(LS)
                .append(this.periodMonitor.status())
                .append(LS);
        if(this.periodMonitor.getExceptionCount().get() > 0){
            sb.append(", 分时内发生异常的任务数=").append(this.periodMonitor.getExceptionCount().get()).append(", 最近X条异常信息=").append(this.periodMonitor.getLatestException().toString()).append(LS);
        }

        long periodStart = this.periodMonitor.getStartTime();
        //分时信息统计完后，立即清空以备下一轮统计
        this.periodMonitor.clear();

        sb.append("details:线程池明细信息, 统计后清空?").append(clear).append(LS);
        sb.append(this.threadPoolTimeMonitor.status(clear)).append(LS);
        if(showDetails){
            long periodTime = System.currentTimeMillis() - periodStart;
            for (ThreadPoolExecutor threadPoolExecutor : this.threadPoolExecutors) {
                long workTime = this.threadPoolExecutorWorkTimeMap.get(threadPoolExecutor).get();
                double workRatio = workTime * 1d / periodTime;
                long workCount = this.threadPoolExecutorWorkCountMap.get(threadPoolExecutor).get();
                sb.append(threadPoolExecutor.toString()).append(LS)
                        .append("period time=").append(periodTime).append("ms").append(", work time=").append(workTime).append("ms, idle time=")
                        .append(periodTime - workTime).append("ms, work ratio=").append(String.format("%.1f", workRatio * 100)).append("%")
                        .append(", processed task=").append(workCount).append(", avg task cost(不含等待)=").append(String.format("%.1f", workTime*1d/workCount)).append("ms").append(LS);
            }
        }
        if(clear){
            this.clear();
        }
        return sb.toString();
    }

    private void clear(){
        this.threadPoolExecutorWorkTimeMap.forEach((a, b) -> b.set(0L));
        this.threadPoolExecutorWorkCountMap.forEach((a, b) -> b.set(0L));

//        this.getRejectedExecutionHandler().clearRejectedCount();
    }

    public void shutdown() {
        for (ThreadPoolExecutor threadPoolExecutor : this.threadPoolExecutors) {
            threadPoolExecutor.shutdown();
        }
        allThreadPools.remove(this);
    }

    public List<Runnable> shutdownNow() {
        List<Runnable> runnableList = new ArrayList<>();
        for (ThreadPoolExecutor threadPoolExecutor : this.threadPoolExecutors) {
            runnableList.addAll(threadPoolExecutor.shutdownNow());
        }
        allThreadPools.remove(this);
        return runnableList;
    }

    public boolean isShutdown() {
        boolean shutdown = true;
        for (ThreadPoolExecutor threadPoolExecutor : this.threadPoolExecutors) {
            shutdown = shutdown && threadPoolExecutor.isShutdown();
        }
        return shutdown;
    }

    public void setLogWhenTaskSubmitFailed(boolean logWhenTaskSubmitFailed) {
        this.getRejectedExecutionHandler().setLogWhenTaskSubmitFailed(logWhenTaskSubmitFailed);
    }

    public <T> void reportDone(CallbackFutureTask<T> callbackFutureTask, ExecutorService executorService, long waitTime, long executeTime) {
        if(this.threadPoolExecutorWorkTimeMap.get(executorService).addAndGet(executeTime) < 0){
            this.threadPoolExecutorWorkTimeMap.get(executorService).set(executeTime);
            return ;
        }
        this.threadPoolExecutorWorkCountMap.get(executorService).incrementAndGet();

        this.summaryMonitor.reportDone(executeTime + waitTime);
        this.periodMonitor.reportDone(executeTime + waitTime);

        this.threadPoolTimeMonitor.addRecord(waitTime, executeTime);
    }

    public <T> void reportException(CallbackFutureTask<T> callbackFutureTask, ExecutorService executorService, Throwable throwable){
        this.summaryMonitor.reportException(throwable);
        this.periodMonitor.reportException(throwable);
    }

    public void setStickyThreadChooser(StickyThreadChooser stickyThreadChooser) {
        this.stickyThreadChooser = stickyThreadChooser;
    }

    protected <T> void taskSubmitted(ExecutorService executorService, String key, CallbackFutureTask<T> futureTask){
        this.summaryMonitor.taskSubmitted();
        this.periodMonitor.taskSubmitted();
    }

    protected <T> void taskSubmitted(){
        this.summaryMonitor.taskSubmitted();
        this.periodMonitor.taskSubmitted();
    }

    //==============thread factory==============
    public static class StickyThreadFactory implements ThreadFactory {
        private final ThreadGroup group;
        private final AtomicInteger threadNumber = new AtomicInteger(1);
        private final String namePrefix;

        public StickyThreadFactory(String namePrefix) {
            SecurityManager s = System.getSecurityManager();
            group = (s != null) ? s.getThreadGroup() : Thread.currentThread().getThreadGroup();
            this.namePrefix = namePrefix;
        }

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(group, r,
                    namePrefix + threadNumber.getAndIncrement(),
                    0);
            if (t.isDaemon()) {
                t.setDaemon(false);
            }
            if (t.getPriority() != Thread.NORM_PRIORITY) {
                t.setPriority(Thread.NORM_PRIORITY);
            }

            t.setUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
                @Override
                public void uncaughtException(Thread t, Throwable e) {
                    log.error("execute task failed, t={}", t, e);
                }
            });
            return t;
        }

        public String getNamePrefix() {
            return namePrefix;
        }

        @Override
        public String toString() {
            return "StickyThreadFactory{" +
                    "namePrefix='" + namePrefix + '\'' +
                    '}';
        }
    }

    //================reject handler===============
    private static abstract class MyRejectedExecutionHandler implements RejectedExecutionHandler{
        private boolean logWhenTaskSubmitFailed = true;
        private final AtomicLong rejectedCount = new AtomicLong();
        private final AtomicLong discardedCount = new AtomicLong();

        @Override
        public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
            if(logWhenTaskSubmitFailed){
                log.warn("task rejected, r={}", r);
            }
            rejectedCount.incrementAndGet();
            this.doReject(r, executor);
        }

        protected abstract void doReject(Runnable r, ThreadPoolExecutor executor);

        public long getRejectedCount(){
            return this.rejectedCount.longValue();
        }

        public void clearRejectedCount(){
            this.rejectedCount.set(0L);
        }

        public void setLogWhenTaskSubmitFailed(boolean logWhenTaskSubmitFailed) {
            this.logWhenTaskSubmitFailed = logWhenTaskSubmitFailed;
        }

        public long getDiscardedCount() {
            return discardedCount.get();
        }

        public void increaseDiscardCount(){
            this.discardedCount.incrementAndGet();
        }
    }

    public static class DiscardOldestAndLogRejectHandler extends MyRejectedExecutionHandler implements RejectedExecutionHandler{

        @Override
        protected void doReject(Runnable r, ThreadPoolExecutor executor) {
            if(!executor.isShutdown()){
                executor.getQueue().poll();
                this.increaseDiscardCount();
                executor.execute(r);
            }
        }
    }

    public static class AbortAndLogRejectHandler extends MyRejectedExecutionHandler implements RejectedExecutionHandler{
        @Override
        protected void doReject(Runnable r, ThreadPoolExecutor executor) {
            throw new RejectedExecutionException("Task " + r.toString() +
                    " rejected from " + executor.toString());
        }
    }

    public static class DiscardAndLogRejectHandler extends MyRejectedExecutionHandler implements RejectedExecutionHandler{

        @Override
        protected void doReject(Runnable r, ThreadPoolExecutor executor) {
            this.increaseDiscardCount();
        }
    }

    public static class CallerRunAndLogRejectHandler extends MyRejectedExecutionHandler implements RejectedExecutionHandler{

        @Override
        protected void doReject(Runnable r, ThreadPoolExecutor executor) {
            if (!executor.isShutdown()) {
                r.run();
            }
        }
    }

    /**
     * 重试策略
     */
    public static class RetryAndLogRejectHandler extends MyRejectedExecutionHandler implements RejectedExecutionHandler{
        /**
         * 重试次数阈值
         */
        private int retryThreshold = 1;
        /**
         * 每次重试间隔, ms
         */
        private int retryInterval = 100;

        /**
         * 最后还没提交成功的话，是否直接丢弃该任务，false的话会抛异常
         */
        private boolean discardAtLast = false;

        public RetryAndLogRejectHandler(){

        }

        public RetryAndLogRejectHandler(int retryInterval, int retryThreshold, boolean discardAtLast){
            this.retryInterval = retryInterval;
            this.retryThreshold = retryThreshold;
            this.discardAtLast = discardAtLast;
        }

        @Override
        public void doReject(Runnable r, ThreadPoolExecutor executor) {
            if (!executor.isShutdown()) {
                boolean b = this.increaseRejectCount(r);
                if(b){
                    Uninterruptibles.sleepUninterruptibly(retryInterval, TimeUnit.MILLISECONDS);
                    executor.execute(r);
                }else if(!discardAtLast){
                    throw new RejectedExecutionException("eventually rejected after try " + this.retryThreshold + " times, r=" + r);
                }else{
                    this.increaseDiscardCount();
                }
            }
        }

        private boolean increaseRejectCount(Runnable r){
            if(r instanceof CallbackFutureTask){
                if(((CallbackFutureTask) r).getRetriedCount() >= this.retryThreshold){
                    return false;
                }
                ((CallbackFutureTask) r).increaseRetriedCount();
                return true;
            }else if(r instanceof FutureTask){
                try{
                    Field callableField = FieldUtils.getDeclaredField(FutureTask.class, "callable", true);
                    Object o = callableField.get(r);
                    Field taskField = FieldUtils.getDeclaredField(o.getClass(), "task", true);
                    CallbackFutureTask callbackFutureTask = (CallbackFutureTask) taskField.get(o);
                    if(callbackFutureTask.getRetriedCount() >= this.retryThreshold){
                        return false;
                    }
                    callbackFutureTask.increaseRetriedCount();
                    return true;
                }catch (Exception e){
                    throw new RejectedExecutionException("unknown task: " + r);
                }
            }else{
                throw new RejectedExecutionException("unknown task: " + r);
            }
        }
    }

    //===========reject handler end==================
}
