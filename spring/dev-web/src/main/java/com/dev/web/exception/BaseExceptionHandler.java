package com.dev.web.exception;

import com.dev.common.errors.CommonError;
import com.dev.common.exception.BusinessException;
import com.dev.common.exception.lock.LockException;
import com.dev.common.pojo.vo.RespVO;
import com.dev.web.exception.utils.I18nErrMsgUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;

/**
 * 基础异常处理器
 *
 * @author zhuyouyi
 * @date 2022年02月24日
 */
@Slf4j
public class BaseExceptionHandler {

    /*========== 自定义异常 Begin ==========*/

    /**
     * 处理业务异常
     *
     * @param request {@link HttpServletRequest}
     * @param ex      {@link BusinessException}
     * @return {@link RespVO}
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(BusinessException.class)
    public RespVO<Void> handle(HttpServletRequest request, BusinessException ex) {
        logError(request, ex);
        return failure(ex);
    }

    /**
     * 处理锁异常
     *
     * @param request {@link HttpServletRequest}
     * @param ex      {@link LockException}
     * @return {@link RespVO}
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(LockException.class)
    public RespVO<Void> handle(HttpServletRequest request, LockException ex) {
        logError(request, ex);
        return failure(CommonError.LOCK_FAILED.build());
    }

    /*========== 自定义异常 Begin ==========*/

    /*========== 通用异常 Begin ==========*/

    /**
     * 处理异常
     *
     * @param request {@link HttpServletRequest}
     * @param ex      {@link Exception}
     * @return {@link RespVO}
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(Exception.class)
    public RespVO<Void> handle(HttpServletRequest request, Exception ex) {
        logError(request, ex);
        return failure(CommonError.INTERNAL_SERVER_ERROR.build());
    }

    /*========== 通用异常 End ==========*/

    /*========== Spring异常 Begin ==========*/

    /**
     * 处理异常
     *
     * @param request {@link HttpServletRequest}
     * @param ex      {@link HttpRequestMethodNotSupportedException}
     * @return {@link RespVO}
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public RespVO<Void> handle(HttpServletRequest request, HttpRequestMethodNotSupportedException ex) {
        logError(request, ex);
        return failure(CommonError.NOT_FOUND.build());
    }

    /**
     * Controller 里标注 @RequestBody 的属性在 validate fail 时会抛出 MethodArgumentNotValidException
     *
     * @param request {@link HttpServletRequest}
     * @param ex      {@link MethodArgumentNotValidException}
     * @return {@link RespVO}
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler({MethodArgumentNotValidException.class})
    public RespVO<Void> handle(HttpServletRequest request,
                               MethodArgumentNotValidException ex) {
        logError(request, ex);
        return RespVO.failure(CommonError.PARAM_ILLEGAL.build().getCode(),
                ex.getBindingResult().getFieldErrors().stream().map(FieldError::getDefaultMessage).collect(Collectors.joining(",")));
    }

    /**
     * Controller 里标注 @RequestBody 的属性在 validate fail 时会抛出 HandlerMethodValidationException
     *
     * @param request {@link HttpServletRequest}
     * @param ex      {@link HandlerMethodValidationException}
     * @return {@link RespVO}
     */
//    @ResponseStatus(HttpStatus.OK)
//    @ExceptionHandler({HandlerMethodValidationException.class})
//    public RespVO<Void> handle(HttpServletRequest request,
//                               HandlerMethodValidationException ex) {
//        logError(request, ex);
//        return RespVO.failure(CommonError.PARAM_ILLEGAL.build().getCode(),
//                ex.getAllErrors().stream().map(MessageSourceResolvable::getDefaultMessage).collect(Collectors.joining(",")));
//    }

//    /**
//     * Controller 里标注 @RequestParam 的属性在 validate fail 时会抛出 ConstraintViolationException
//     *
//     * @param request {@link HttpServletRequest}
//     * @param ex      {@link ConstraintViolationException}
//     * @return {@link RespVO}
//     */
//    @ResponseStatus(HttpStatus.OK)
//    @ExceptionHandler(ConstraintViolationException.class)
//    public RespVO<Void> handle(HttpServletRequest request,
//                               ConstraintViolationException ex) {
//        logError(request, ex);
//        return RespVO.failure(CommonError.PARAM_ILLEGAL.build().getCode(),
//                ex.getConstraintViolations().stream().map(ConstraintViolation::getMessage).collect(Collectors.joining(",")));
//    }

    /**
     * NumberFormatException
     *
     * @param request {@link HttpServletRequest}
     * @param ex      {@link NumberFormatException}
     * @return {@link RespVO}
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(NumberFormatException.class)
    public RespVO<Void> handle(HttpServletRequest request,
                               NumberFormatException ex) {
        logError(request, ex);
        return failure(CommonError.PARAM_ILLEGAL.build());
    }

    /**
     * HttpMessageNotReadableException
     *
     * @param request {@link HttpServletRequest}
     * @param ex      {@link HttpMessageNotReadableException}
     * @return {@link RespVO}
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler({HttpMessageNotReadableException.class})
    public RespVO<Void> handle(HttpServletRequest request,
                               HttpMessageNotReadableException ex) {
        logError(request, ex);
        return failure(CommonError.PARAM_ILLEGAL.build());
    }

    /**
     * HttpMediaTypeNotSupportedException
     *
     * @param request {@link HttpServletRequest}
     * @param ex      {@link HttpMediaTypeNotSupportedException}
     * @return {@link RespVO}
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler({HttpMediaTypeNotSupportedException.class})
    public RespVO<Void> handle(HttpServletRequest request,
                               HttpMediaTypeNotSupportedException ex) {
        logError(request, ex);
        return failure(CommonError.PARAM_FORMAT_ILLEGAL.build());
    }

    /**
     * ServletRequestBindingException
     *
     * @param request {@link HttpServletRequest}
     * @param ex      {@link ServletRequestBindingException}
     * @return {@link RespVO}
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler({ServletRequestBindingException.class})
    public RespVO<Void> handle(HttpServletRequest request,
                               ServletRequestBindingException ex) {
        logError(request, ex);
        return failure(CommonError.PARAM_LACK.build());
    }

    /**
     * 处理MissingServletRequestParameterException
     *
     * @param request {@link HttpServletRequest}
     * @param ex      {@link MissingServletRequestParameterException}
     * @return {@link RespVO}
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public RespVO<Void> handle(HttpServletRequest request, MissingServletRequestParameterException ex) {
        logError(request, ex);
        return RespVO.failure(CommonError.PARAM_LACK.build().getCode(), ex.getMessage());
    }

    /**
     * 处理BindException
     *
     * @param request {@link HttpServletRequest}
     * @param ex      {@link BindException}
     * @return {@link RespVO}
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(BindException.class)
    public RespVO<Void> handle(HttpServletRequest request, BindException ex) {
        logError(request, ex);
        return RespVO.failure(CommonError.PARAM_ILLEGAL.build().getCode(),
                ex.getBindingResult().getFieldErrors().stream().map(FieldError::getDefaultMessage).collect(Collectors.joining(",")));
    }

    /**
     * 处理MethodArgumentTypeMismatchException
     *
     * @param request {@link HttpServletRequest}
     * @param ex      {@link MethodArgumentTypeMismatchException}
     * @return {@link RespVO}
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public RespVO<Void> handle(HttpServletRequest request, MethodArgumentTypeMismatchException ex) {
        logError(request, ex);
        return RespVO.failure(CommonError.PARAM_ILLEGAL.build().getCode(),
                ex.getName() + " should be " + ex.getParameter().getParameterType());
    }

    /**
     * 处理MaxUploadSizeExceededException
     *
     * @param request {@link HttpServletRequest}
     * @param ex      {@link MaxUploadSizeExceededException}
     * @return {@link RespVO}
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public RespVO<Void> handle(HttpServletRequest request, MaxUploadSizeExceededException ex) {
        logError(request, ex);
        return failure(CommonError.UPLOAD_FILE_TOO_LARGE.build());
    }

    /**
     * 处理NoResourceFoundException
     *
     * @param request {@link HttpServletRequest}
     * @param ex      {@link NoResourceFoundException}
     * @return {@link RespVO}
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(NoResourceFoundException.class)
    public RespVO<Void> handle(HttpServletRequest request, NoResourceFoundException ex) {
        log.error("uri:{}, method:{}", request.getRequestURI(), request.getMethod());
        return failure(CommonError.NOT_FOUND.build());
    }

    /*========== Spring异常 End ==========*/

    private void logError(HttpServletRequest request, Throwable ex) {
        log.error("uri:{}, method:{}, ex:{}", request.getRequestURI(), request.getMethod(), ExceptionUtils.getStackTrace(ex));
    }

    private RespVO<Void> failure(BusinessException ex) {
        return RespVO.failure(ex.getCode(),
                StringUtils.isNotBlank(ex.getMsgCode())
                        ? I18nErrMsgUtils.getOrDefault(ex.getMsgCode(), ex.getMessage(), ex.getMsgArgs())
                        : ex.getMsgFormat().formatted(ex.getMsgArgs()));
    }
}
