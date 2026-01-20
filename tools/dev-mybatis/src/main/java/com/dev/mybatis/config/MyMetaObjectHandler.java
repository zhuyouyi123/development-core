package com.dev.mybatis.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.dev.common.holder.UserHolder;
import com.dev.common.pojo.holder.UserInfo;
import org.apache.ibatis.reflection.MetaObject;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 自定义的对象处理器
 *
 * @author zhuyouyi
 * @date 2022年07月26日
 */
public class MyMetaObjectHandler implements MetaObjectHandler {

    private static final String CREATOR_ID = "creatorId";
    private static final String CREATOR_NAME = "creatorName";
    private static final String UPDATER_ID = "updaterId";
    private static final String UPDATER_NAME = "updaterName";
    private static final String CREATE_TIME = "createTime";
    private static final String UPDATE_TIME = "updateTime";

    @Override
    public void insertFill(MetaObject metaObject) {

        UserInfo userInfo = UserHolder.get();
        if (Objects.nonNull(userInfo)) {
            if (Objects.isNull(getFieldValByName(CREATOR_ID, metaObject))) {
                setFieldValByName(CREATOR_ID, userInfo.getUserId(), metaObject);
            }
            if (Objects.isNull(getFieldValByName(CREATOR_NAME, metaObject))) {
                setFieldValByName(CREATOR_NAME, userInfo.getUsername(), metaObject);
            }
            if (Objects.isNull(getFieldValByName(UPDATER_ID, metaObject))) {
                setFieldValByName(UPDATER_ID, userInfo.getUserId(), metaObject);
            }
            if (Objects.isNull(getFieldValByName(UPDATER_NAME, metaObject))) {
                setFieldValByName(UPDATER_NAME, userInfo.getUsername(), metaObject);
            }
        }

        if (Objects.isNull(getFieldValByName(CREATE_TIME, metaObject))) {
            setFieldValByName(CREATE_TIME, LocalDateTime.now(), metaObject);
        }
        if (Objects.isNull(getFieldValByName(UPDATE_TIME, metaObject))) {
            setFieldValByName(UPDATE_TIME, LocalDateTime.now(), metaObject);
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {

        UserInfo userInfo = UserHolder.get();
        if (Objects.nonNull(userInfo)) {
            if (Objects.isNull(getFieldValByName(UPDATER_ID, metaObject))) {
                setFieldValByName(UPDATER_ID, userInfo.getUserId(), metaObject);
            }
            if (Objects.isNull(getFieldValByName(UPDATER_NAME, metaObject))) {
                setFieldValByName(UPDATER_NAME, userInfo.getUsername(), metaObject);
            }
        }

        if (Objects.isNull(getFieldValByName(UPDATE_TIME, metaObject))) {
            setFieldValByName(UPDATE_TIME, LocalDateTime.now(), metaObject);
        }
    }
}
