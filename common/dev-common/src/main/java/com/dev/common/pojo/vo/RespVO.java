package com.dev.common.pojo.vo;

import com.dev.constants.Constants;
import lombok.Data;

import java.util.Arrays;
import java.util.List;

/**
 * 响应VO
 *
 * @param <T> 数据类
 */
@Data
public class RespVO<T> {

    private static final long serialVersionUID = -1L;

    private static final String DEFAULT_SUCCESS_MSG = "success";

    /**
     * 错误code
     */
    private Integer errorCode;
    /**
     * 错误信息
     */
    private List<String> errorMsg;
    /**
     * 数据
     */
    private T data;

    private RespVO(Integer errorCode, String... errorMsg) {
        this.errorCode = errorCode;
        this.errorMsg = Arrays.asList(errorMsg);
    }

    /**
     * 成功
     *
     * @param <T> 数据类
     * @return {@link RespVO}
     */
    public static <T> RespVO<T> success() {
        return new RespVO<>(Constants.DEFAULT_REQUEST_SUCCESS_CODE, DEFAULT_SUCCESS_MSG);
    }

    /**
     * 成功
     *
     * @param <T>  数据类
     * @param data 数据
     * @return {@link RespVO}
     */
    public static <T> RespVO<T> success(T data) {
        RespVO<T> vo = new RespVO<>(Constants.DEFAULT_REQUEST_SUCCESS_CODE, DEFAULT_SUCCESS_MSG);
        vo.setData(data);
        return vo;
    }

    /**
     * 失败
     *
     * @param <T>       数据类
     * @param errorCode 错误code
     * @param errorMsg  错误信息
     * @return {@link RespVO}
     */
    public static <T> RespVO<T> failure(int errorCode, String... errorMsg) {
        return new RespVO<>(errorCode, errorMsg);
    }

    public static <T> RespVO<T> failure(String... errorMsg) {
        return new RespVO<>(Constants.DEFAULT_REQUEST_FAIL_CODE, errorMsg);
    }
}
