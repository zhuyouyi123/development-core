package com.dev.common.pojo.vo;

import lombok.Setter;

/**
 * BaseVO
 * <p>
 * mongodb仓储层专用
 *
 * @author zhuyouyi
 * @date 2022年10月28日
 */
public class BaseVO {

    /**
     * id
     */
    @Setter
    private String _id;

    /**
     * 获取id
     *
     * @return {@link String}
     */
    public String getId() {
        return _id;
    }

}
