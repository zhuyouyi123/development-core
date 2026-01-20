package com.dev.common.stickythread;

import com.dev.common.utils.DateUtil;
import lombok.Getter;

import java.util.Collections;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 线程池运行数据监控
 */
@Getter
public class ThreadPoolStatisticsMonitor {
    protected static final String LS = System.getProperty("line.separator");
    private final static int LATEST_EXCEPTION_COUNT = 10;

    private long startTime = System.currentTimeMillis();
    private final AtomicLong submittedTaskCount = new AtomicLong();
    private final AtomicLong successCount = new AtomicLong();
    private final AtomicLong successTime = new AtomicLong();
    private final AtomicLong exceptionCount = new AtomicLong();
    private final List<String> latestException = Collections.synchronizedList(new LinkedList<>());


    public void clear() {
        this.startTime = System.currentTimeMillis();
        submittedTaskCount.set(0L);
        successCount.set(0L);
        successTime.set(0L);
        exceptionCount.set(0);
        latestException.clear();
    }

    public void reportDone(long time) {
        boolean b = successCount.incrementAndGet() < 0;
        boolean b2 = successTime.addAndGet(time) < 0;
        if(b || b2){
            successCount.set(1);
            successTime.set(time);
        }
    }

    public void reportException(Throwable throwable){
        this.exceptionCount.incrementAndGet();
        this.latestException.add(DateUtil.formatDate(new Date(), DateUtil.DEFAULT_FORMAT_DATE_TIME) + ": " + throwable.getMessage());
        if(latestException.size() > LATEST_EXCEPTION_COUNT){
            //如果错误太多，则删除最开头的任务
            latestException.remove(0);
        }
    }

    public void taskSubmitted() {
        if(submittedTaskCount.incrementAndGet() < 0){
            this.submittedTaskCount.set(1L);
        }
    }

    public String status(){
        return "提交任务总数=" + this.submittedTaskCount.get() +
                ", 提交任务速率=" + String.format("%.1f", this.submittedTaskCount.get() * 1000d / (System.currentTimeMillis() - this.startTime)) + "/s" +
                ", 已执行任务总数=" + this.successCount.get() +
                ", 任务总耗时=" + DateUtil.toHuman(this.successTime.get()) +
                ", 任务平均耗时(含等待)=" + String.format("%.1f", this.successTime.get() * 1d / this.successCount.get()) + "ms";
    }
}
