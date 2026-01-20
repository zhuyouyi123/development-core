package com.dev.common.holder;

/**
 * 请求Body Holder
 *
 * @author zhuyouyi
 * @date 2023年04月17日
 */
public class RequestBodyHolder {

    private static final ThreadLocal<String> holder = new ThreadLocal<>();

    /**
     * 设置
     *
     * @param requestBody {@link String}
     */
    public static void set(String requestBody) {
        holder.set(requestBody);
    }

    /**
     * 获取
     *
     * @return {@link String}
     */
    public static String get() {
        return holder.get();
    }

    /**
     * 清空
     */
    public static void remove() {
        holder.remove();
    }
}
