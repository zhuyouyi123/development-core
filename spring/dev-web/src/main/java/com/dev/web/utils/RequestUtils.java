package com.dev.web.utils;

import com.dev.web.constants.WebConstants;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.ArrayUtils;

import java.util.Arrays;

/**
 * 请求工具类
 *
 * @author zhuyouyi
 * @date 2022年03月03日
 */
public class RequestUtils {

    /**
     * 根据名字获取cookie值
     *
     * @param request {@link HttpServletRequest}
     * @param name    name
     * @return {@link String}
     */
    public static String getCookieValueByName(HttpServletRequest request, String name) {
        if (ArrayUtils.isEmpty(request.getCookies())) {
            return null;
        }
        return Arrays.stream(request.getCookies())
                .filter(cookie -> cookie.getName().equals(name))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
    }

    /**
     * 获取页码
     *
     * @param request {@link HttpServletRequest}
     * @return 返回 页码
     */
    public static int getPageNum(HttpServletRequest request) {
        return getInt(request, WebConstants.PAGE_NUM, WebConstants.DEFAULT_PAGE_NUM, Integer.MAX_VALUE);
    }

    /**
     * 获取页面大小
     *
     * @param request {@link HttpServletRequest}
     * @return 返回 页面大小
     */
    public static int getPageSize(HttpServletRequest request) {
        return getInt(request, WebConstants.PAGE_SIZE, WebConstants.DEFAULT_PAGE_SIZE, WebConstants.MAX_PAGE_SIZE);
    }

    /**
     * 获取请求ip地址
     *
     * @param request {@link HttpServletRequest}
     * @return {@link String}
     */
    public static String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    private static int getInt(HttpServletRequest request, String paramName, int defaultValue, int maxValue) {
        try {
            int val = Integer.parseInt(request.getParameter(paramName));
            if (val <= 0) {
                val = defaultValue;
            }

            val = Math.min(val, maxValue);
            return val;
        } catch (Exception var5) {
            return defaultValue;
        }
    }
}
