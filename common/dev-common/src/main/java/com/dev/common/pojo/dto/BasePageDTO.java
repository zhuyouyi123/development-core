package com.dev.common.pojo.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 基础分页DTO
 *
 * @author zhuyouyi
 * @date 2022年03月03日
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BasePageDTO extends BaseDTO {

    /**
     * 页码，从1开始
     */
    private Integer pageNum;
    /**
     * 页面大小
     */
    private Integer pageSize;

}
