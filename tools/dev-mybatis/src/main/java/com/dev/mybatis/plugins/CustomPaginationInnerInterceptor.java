package com.dev.mybatis.plugins;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * CustomPaginationInnerInterceptor
 *
 * @author zhuyouyi
 * @date 2025年02月26日
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CustomPaginationInnerInterceptor extends PaginationInnerInterceptor {

    /**
     * count 查询之后,是否继续执行分页
     *
     * @param page 分页对象
     * @return 是否
     */
    @Override
    protected boolean continuePage(IPage<?> page) {
        if (page.getTotal() <= 0) {
            return false;
        }
        if (page.getCurrent() > page.getPages()) {
            // 超过最大范围，则返回最后一页
            page.setCurrent(page.getPages());
        }
        return true;
    }
}
