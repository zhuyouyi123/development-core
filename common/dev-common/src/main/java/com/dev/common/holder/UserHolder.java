package com.dev.common.holder;


import com.dev.common.pojo.holder.UserInfo;

/**
 * 用户holder
 */
public class UserHolder {

    private static final ThreadLocal<UserInfo> holder = new ThreadLocal<>();
    private static final ThreadLocal<String> accessTokenHolder = new ThreadLocal<>();

    /**
     * 设置
     *
     * @param info        {@link UserInfo}
     * @param accessToken access token
     */
    public static void set(UserInfo info, String accessToken) {
        holder.set(info);
        accessTokenHolder.set(accessToken);
    }

    /**
     * 设置
     *
     * @param info {@link UserInfo}
     */
    public static void set(UserInfo info) {
        holder.set(info);
    }

    /**
     * 获取
     *
     * @return {@link UserInfo}
     */
    public static UserInfo get() {
        return holder.get();
    }

    /**
     * 获取 access token
     *
     * @return {@link String}
     */
    public static String getAccessToken() {
        return accessTokenHolder.get();
    }

    /**
     * 清空
     */
    public static void remove() {
        holder.remove();
        accessTokenHolder.remove();
    }

}
