package com.dev.common.utils;

import com.dev.common.pojo.bo.Pair;
import lombok.extern.slf4j.Slf4j;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

/**
 * 本地主机工具类
 *
 * @author zhuyouyi
 * @date 2021年04月19日
 */
@Slf4j
public class LocalHostHelper {

    private final Object localIpRefreshLock = new Object();

    /**
     * 缓存有效期
     */
    private static final long LOCAL_IP_CACHE_TTL = 5 * 60 * 1000;
    /**
     * left -> 上次刷新时间，right -> ip
     */
    private Pair<Long, String> localIpCache;

    private static class Holder {
        private static final LocalHostHelper INSTANCE = new LocalHostHelper();
    }

    /**
     * 单例
     *
     * @return {@link LocalHostHelper}
     */
    public static LocalHostHelper instance() {
        return Holder.INSTANCE;
    }

    /**
     * 获取本地地址
     *
     * @return {@link String}
     */
    public String getLocalIp() {
        // 如果缓存存在且有效，则直接返回
        if (null != localIpCache && System.currentTimeMillis() - localIpCache.fst < LOCAL_IP_CACHE_TTL) {
            return localIpCache.snd;
        }
        synchronized (localIpRefreshLock) {
            localIpCache = Pair.of(System.currentTimeMillis(), refreshLocalIp());
        }
        return localIpCache.snd;
    }

    private String refreshLocalIp() {
        try {
            Enumeration<NetworkInterface> allNetInterfaces = NetworkInterface.getNetworkInterfaces();
            while (allNetInterfaces.hasMoreElements()) {
                NetworkInterface netInterface = allNetInterfaces.nextElement();
                Enumeration<InetAddress> addresses = netInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress ip = addresses.nextElement();
                    if (ip instanceof Inet4Address
                            // loopback地址即本机地址，IPv4的loopback范围是127.0.0.0 ~ 127.255.255.255
                            && !ip.isLoopbackAddress()
                            && !ip.getHostAddress().contains(":")) {
                        log.debug("refresh ip successfully, ip:{}", ip.getHostAddress());
                        return ip.getHostAddress();
                    }
                }
            }
        } catch (Exception e) {
            log.warn("cannot get ip");
        }
        return "Null";
    }

}
