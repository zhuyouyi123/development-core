package com.dev.web.aop;

import com.dev.common.holder.PageHolder;
import com.dev.common.pojo.dto.BaseDTO;
import com.dev.common.pojo.dto.BasePageDTO;
import com.dev.web.constants.WebConstants;
import com.dev.web.utils.RequestUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

/**
 * 请求前置切面
 *
 * @author zhuyouyi
 * @date 2022年03月03日
 */
@Aspect
@Order(1)
@Component
public class RequestBeforeAspect {

    /**
     * 切面
     */
    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *)")
    public void pointcut() {
    }

    /**
     * 前置处理
     *
     * @param point {@link JoinPoint}
     * @throws Throwable the throwable
     */
    @Before("pointcut()")
    public void doBefore(JoinPoint point) throws Throwable {

        // 处理 RequestParam 分页信息
        ServletRequestAttributes sra = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (null != sra) {
            HttpServletRequest request = sra.getRequest();
            PageHolder.set(RequestUtils.getPageNum(request), RequestUtils.getPageSize(request));
        }

        // 参数处理
        Arrays.stream(point.getArgs()).forEach(arg -> {

            // 统一处理请求参数
            if (arg instanceof BaseDTO) {
                ((BaseDTO) arg).preHandle();
                ((BaseDTO) arg).validate();
            }

            // 处理 RequestBody 分页信息
            if (arg instanceof BasePageDTO) {
                BasePageDTO dto = (BasePageDTO) arg;
                if (null == dto.getPageNum()) {
                    dto.setPageNum(WebConstants.DEFAULT_PAGE_NUM);
                }
                if (null == dto.getPageSize() || dto.getPageSize() < 1) {
                    dto.setPageSize(WebConstants.DEFAULT_PAGE_SIZE);
                } else {
                    if (dto.getPageSize() > WebConstants.MAX_PAGE_SIZE) {
                        dto.setPageSize(WebConstants.MAX_PAGE_SIZE);
                    }
                }
                PageHolder.set(dto.getPageNum(), dto.getPageSize());
            }
        });
    }
}
