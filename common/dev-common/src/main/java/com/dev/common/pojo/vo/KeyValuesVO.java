package com.dev.common.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 键值信息
 *
 * @author zhuyouyi
 * @date 2021年12月13日
 */
@Data
@AllArgsConstructor
@Builder
public class KeyValuesVO<T> {

    /**
     * 键
     */
    private String  key;
    /**
     * 描述
     */
    private String  desc;
    /**
     * 值列表
     */
    private List<T> values;
}
