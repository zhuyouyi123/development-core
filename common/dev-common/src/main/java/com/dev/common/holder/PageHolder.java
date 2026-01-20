package com.dev.common.holder;


import cn.hutool.core.lang.Pair;

/**
 * 分页Holder
 *
 * @author zhuyouyi
 * @date 2022年03月03日
 */
public class PageHolder {

    private static final ThreadLocal<Pair<Integer, Integer>> holder = new ThreadLocal<>();

    /**
     * 设置
     *
     * @param pageNum  页码
     * @param pageSize 页面大小
     */
    public static void set(int pageNum, int pageSize) {
        holder.set(Pair.of(pageNum, pageSize));
    }

    /**
     * 获取页码
     *
     * @return 返回 页码
     */
    public static int getPageNum() {
        return holder.get().getKey();
    }

    /**
     * 获取页面大小
     *
     * @return 返回 页面大小
     */
    public static int getPageSize() {
        return holder.get().getValue();
    }

    /**
     * 清空
     */
    public static void remove() {
        holder.remove();
    }

}
