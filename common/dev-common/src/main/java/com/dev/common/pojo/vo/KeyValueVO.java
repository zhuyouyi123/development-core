package com.dev.common.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * 键值信息
 *
 * @author zhuyouyi
 * @date 2021年12月13日
 */
@Data
@AllArgsConstructor
@Builder
public class KeyValueVO {

    /**
     * 键
     */
    private String key;
    /**
     * 描述
     */
    private String desc;
    /**
     * 值
     */
    private String value;

}
