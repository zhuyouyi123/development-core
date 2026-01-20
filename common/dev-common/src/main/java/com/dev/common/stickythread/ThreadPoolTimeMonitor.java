package com.dev.common.stickythread;

import com.dev.common.pojo.bo.Pair;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 线程池执行时间统计（不统计异常）
 */
@Slf4j
public class ThreadPoolTimeMonitor {
    private static final String LS = System.getProperty("line.separator");

    // 任务在线程池中等待时间  左开右闭区间
    private Pair[] waitMsArray = new Pair[]{Pair.of(0L, 2L), Pair.of(2L, 5L), Pair.of(5L, 10L), Pair.of(10L, 30L), Pair.of(30L, 100L),
            Pair.of(100L, 500L), Pair.of(500L, 1000L), Pair.of(1000L, 3000L), Pair.of(3000L, 10000L), Pair.of(10000L, Long.MAX_VALUE)};
    // map中用区间的右值做key
    private final Map<Long, AtomicLong> waitCountMap = new ConcurrentHashMap<>();

    // 任务执行时间
    private Pair<Long, Long>[] executeMsArray = new Pair[]{Pair.of(0L, 5L), Pair.of(5L, 10L), Pair.of(10L, 20L), Pair.of(20L, 30L), Pair.of(30L, 50L), Pair.of(50L, 100L),
            Pair.of(100L, 300L), Pair.of(300L, 500L), Pair.of(500L, 1000L), Pair.of(1000L, 3000L), Pair.of(3000L, 5000L), Pair.of(5000L, 10000L), Pair.of(10000L, Long.MAX_VALUE)};
    private final Map<Long, AtomicLong> executeCountMap = new ConcurrentHashMap<>();

    /**
     * 等待时间占任务执行总时间的比例，超过该比例输出提示
     * 即等待时间/(等待时间+执行时间) > 0.1
     */
    private double waitPercentThreshold = 0.1d;

    private final AtomicLong totalCount = new AtomicLong();
    private final AtomicLong totalExecuteTime = new AtomicLong();
    private final AtomicLong totalWaitTime = new AtomicLong();

    private long startTime = 0L;

    public ThreadPoolTimeMonitor() {
        this.check(waitMsArray);
        this.check(executeMsArray);
        this.startTime = System.currentTimeMillis();
    }

    public ThreadPoolTimeMonitor(Pair<Long, Long>[] waitMsArray, Pair<Long, Long>[] executeMsArray) {
        this.waitMsArray = waitMsArray;
        this.executeMsArray = executeMsArray;
        this.check(waitMsArray);
        this.check(executeMsArray);
        this.startTime = System.currentTimeMillis();
    }

    public void addRecord(long waitMs, long executeMs) {
        this.addWaitRecord(waitMs);
        this.addExecuteRecord(executeMs);
        this.addCountAndTime(waitMs, executeMs);
    }

    private void addWaitRecord(long ms) {
        Pair<Long, Long> pair = this.getPair(ms, this.waitMsArray);
        if (pair == null) {
            return;
        }
        this.waitCountMap.computeIfAbsent(pair.snd, (t) -> new AtomicLong()).incrementAndGet();
    }

    private void addExecuteRecord(long ms) {
        Pair<Long, Long> pair = this.getPair(ms, this.executeMsArray);
        if (pair == null) {
            return;
        }
        this.executeCountMap.computeIfAbsent(pair.snd, t -> new AtomicLong()).incrementAndGet();
    }

    private void addCountAndTime(long waitMs, long executeMs) {
        this.totalCount.incrementAndGet();
        this.totalExecuteTime.addAndGet(executeMs);
        this.totalWaitTime.addAndGet(waitMs);
        if (this.totalWaitTime.get() < 0 || this.totalExecuteTime.get() < 0) {
            this.totalExecuteTime.set(0);
            this.totalWaitTime.set(0);
            this.totalCount.set(0);
        }
    }

    public String status() {
        return this.status(false);
    }

    public String status(boolean clear) {
        Map<Long, Long> tempWaitCountMap = new HashMap<>();
        this.waitCountMap.forEach((ms, count) -> tempWaitCountMap.put(ms, count.longValue()));

        Map<Long, Long> tempExecuteCountMap = new HashMap<>();
        this.executeCountMap.forEach((ms, count) -> tempExecuteCountMap.put(ms, count.longValue()));

        long tempTotalExecuteTime = this.totalExecuteTime.get();
        long tempTotalWaitTime = this.totalWaitTime.get();
        long tempTotalCount = this.totalCount.get();
        long tempStartTime = this.startTime;

        if (clear) {
            this.clear();
        }

        // 0/0抛异常；1d/0 Infinity; 0d/0 NaN
        double avgExecuteTime = tempTotalExecuteTime * 1d / tempTotalCount;
        double avgWaitTime = tempTotalWaitTime * 1d / tempTotalCount;
        double waitPercent = this.waitPercent(avgWaitTime, avgExecuteTime);

        long totalWait = 0L;
        for (Map.Entry<Long, Long> entry : tempWaitCountMap.entrySet()) {
            totalWait += entry.getValue();
        }

        long tempRealExecuteTime = System.currentTimeMillis() - tempStartTime;
        StringBuilder sb = new StringBuilder(512);
        // 下面的执行总时间是多线程并发执行时间之和
        sb.append("已执行任务总时间(多线程执行耗时累积):").append(tempTotalExecuteTime).append("ms, 任务数:").append(tempTotalCount)
                .append(", 平均等待时间:").append(String.format("%.1f", avgWaitTime)).append("ms, 平均执行时间:").append(String.format("%.1f", avgExecuteTime)).append("ms")
                // 下面的运行时间才是现实中的时间
                .append(LS).append("自然运行时间:").append(tempRealExecuteTime).append("ms, 吞吐量:").append(String.format("%.2f", tempTotalCount * 1000d / tempRealExecuteTime)).append("/s");
        if (!Double.isNaN(waitPercent) && Double.compare(avgWaitTime, 1d) > 0 && Double.compare(waitPercent, waitPercentThreshold) > 0) {
            sb.append(", 等待时间占任务执行时间比例").append(String.format("%.1f", waitPercent * 100)).append("%, 等待时间过长请增加线程数或减小任务执行耗时");
        }
        sb.append(LS).append("任务等待耗时:").append(LS);
        for (Pair<Long, Long> interval : this.waitMsArray) {
            Long val = tempWaitCountMap.getOrDefault(interval.snd, 0L);
            sb.append("(").append(interval.fst).append(", ").append(interval.snd).append("] 区间数量").append(val).append(", 占比 ").append(String.format("%.1f", val * 100d / totalWait)).append("%").append(LS);
        }

        long totalExecute = 0L;
        for (Map.Entry<Long, Long> entry : tempExecuteCountMap.entrySet()) {
            totalExecute += entry.getValue();
        }
        sb.append("任务执行耗时:").append(LS);
        for (Pair<Long, Long> interval : this.executeMsArray) {
            Long val = tempExecuteCountMap.getOrDefault(interval.snd, 0L);
            sb.append("(").append(interval.fst).append(", ").append(interval.snd).append("] 区间数量").append(val).append(", 占比 ").append(String.format("%.1f", val * 100d / totalExecute)).append("%").append(LS);
        }
        return sb.toString();
    }

    public void clear() {
        this.waitCountMap.clear();
        this.executeCountMap.clear();
        this.totalCount.set(0L);
        this.totalExecuteTime.set(0L);
        this.totalWaitTime.set(0L);
        this.startTime = System.currentTimeMillis();
    }

    private double waitPercent(double waitTime, double executeTime) {
        return waitTime / (executeTime + waitTime);
    }

    /**
     * @param ms
     * @param pairs 第一个区间的左边一定要是0
     * @return
     */
    private Pair<Long, Long> getPair(long ms, Pair<Long, Long>[] pairs) {
        if (ms <= 0) {
            return pairs[0];
        }
        for (Pair<Long, Long> pair : pairs) {
            if (ms > pair.fst && ms <= pair.snd) {
                return pair;
            }
        }
        // log.info("没有找到合适区间 {} {}", ms, Arrays.toString(pairs));
        return null;
    }

    private void check(Pair<Long, Long>[] array) {
        if (array[0].fst != 0L) {
            throw new IllegalArgumentException("第一个区间左值必须是0");
        }
        if (array[array.length - 1].snd != Long.MAX_VALUE) {
            throw new IllegalArgumentException("最后一个区间右值必须是long.max_value");
        }
        for (int i = 1; i < array.length - 1; i++) {
            if (!array[i].fst.equals(array[i - 1].snd)) {
                throw new IllegalArgumentException("前后区间不连续");
            }
        }
    }

    public double getWaitPercentThreshold() {
        return waitPercentThreshold;
    }

    public void setWaitPercentThreshold(double waitPercentThreshold) {
        this.waitPercentThreshold = waitPercentThreshold;
    }
}
