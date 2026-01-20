package com.dev.common.errors;


import com.dev.constants.ErrorConstants;
import com.dev.common.exception.BusinessException;
import com.dev.common.exception.IBusinessExceptionBuilder;

/**
 * 通用错误
 *
 * @author zhuyouyi
 * @date 2022年02月24日
 */
public enum CommonError implements IBusinessExceptionBuilder {

    // 系统异常
    INTERNAL_SERVER_ERROR {
        @Override
        public BusinessException build(Object... formatArgs) {
            return BusinessException.of(ErrorConstants.BASE_COMMON + 1, "系统异常", formatArgs);
        }
    },
    NOT_FOUND {
        @Override
        public BusinessException build(Object... formatArgs) {
            return BusinessException.of(ErrorConstants.BASE_COMMON + 2, "找不到页面", formatArgs);
        }
    },
    NOT_LOGIN {
        @Override
        public BusinessException build(Object... formatArgs) {
            return BusinessException.of(ErrorConstants.BASE_COMMON + 3, "当前未登录", formatArgs);
        }
    },
    INVALID_AUTHORIZATION {
        @Override
        public BusinessException build(Object... formatArgs) {
            return BusinessException.of(ErrorConstants.BASE_COMMON + 4, "授权失效", formatArgs);
        }
    },
    SIGNATURE_ILLEGAL {
        @Override
        public BusinessException build(Object... formatArgs) {
            return BusinessException.of(ErrorConstants.BASE_COMMON + 5, "签名验证失败", formatArgs);
        }
    },
    AUTHENTICATION_FAILED {
        @Override
        public BusinessException build(Object... formatArgs) {
            return BusinessException.of(ErrorConstants.BASE_COMMON + 6, "认证失败", formatArgs);
        }
    },

    NO_OPERATION_PERMISSION {
        @Override
        public BusinessException build(Object... formatArgs) {
            return BusinessException.of(ErrorConstants.BASE_COMMON + 7, "无操作权限", formatArgs);
        }
    },
    LOCK_FAILED {
        @Override
        public BusinessException build(Object... formatArgs) {
            return BusinessException.of(ErrorConstants.BASE_COMMON + 8, "锁失败", formatArgs);
        }
    },

    // 参数异常
    PARAM_LACK {
        @Override
        public BusinessException build(Object... formatArgs) {
            return BusinessException.of(ErrorConstants.BASE_COMMON + 9, "参数异常", formatArgs);
        }
    },
    PARAM_ILLEGAL {
        @Override
        public BusinessException build(Object... formatArgs) {
            return BusinessException.of(ErrorConstants.BASE_COMMON + 10, "参数非法", formatArgs);
        }
    },
    PARAM_FORMAT_ILLEGAL {
        @Override
        public BusinessException build(Object... formatArgs) {
            return BusinessException.of(ErrorConstants.BASE_COMMON + 11, "参数格式错误", formatArgs);
        }
    },


    // 数据不合法
    DATA_ILLEGAL {
        @Override
        public BusinessException build(Object... formatArgs) {
            return BusinessException.of(ErrorConstants.BASE_COMMON + 12, "数据不合法", formatArgs);
        }
    },

    // 文件过大
    UPLOAD_FILE_TOO_LARGE {
        @Override
        public BusinessException build(Object... formatArgs) {
            return BusinessException.of(ErrorConstants.BASE_COMMON + 13, "文件过大", formatArgs);
        }
    },

    // 操作异常
    OPERATION_FAILED {
        @Override
        public BusinessException build(Object... formatArgs) {
            return BusinessException.of(ErrorConstants.BASE_COMMON + 14, "操作异常", formatArgs);
        }
    },
    UPDATE_FAILED {
        @Override
        public BusinessException build(Object... formatArgs) {
            return BusinessException.of(ErrorConstants.BASE_COMMON + 15, "更新失败", formatArgs);
        }
    },
    DELETE_FAILED {
        @Override
        public BusinessException build(Object... formatArgs) {
            return BusinessException.of(ErrorConstants.BASE_COMMON + 16, "删除失败", formatArgs);
        }
    },
    ADD_FAILED {
        @Override
        public BusinessException build(Object... formatArgs) {
            return BusinessException.of(ErrorConstants.BASE_COMMON + 17, "添加失败", formatArgs);
        }
    },

    // 通用异常
    RECORD_NOT_EXIST {
        @Override
        public BusinessException build(Object... formatArgs) {
            return BusinessException.of(ErrorConstants.BASE_COMMON + 18, "记录不存在", formatArgs);
        }
    },

    DOWNLOAD_FAILED {
        @Override
        public BusinessException build(Object... formatArgs) {
            return BusinessException.of(ErrorConstants.BASE_COMMON + 19, "下载异常", formatArgs);
        }
    },

    RECORD_EXIST {
        @Override
        public BusinessException build(Object... formatArgs) {
            return BusinessException.of(ErrorConstants.BASE_COMMON + 20, "记录已存在", formatArgs);
        }
    },

    ;


}
