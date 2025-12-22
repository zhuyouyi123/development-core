package com.dev.db.starter.autoconfigure;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.cache.CacheKey;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.springframework.stereotype.Component;

import java.util.Properties;

@Component
@Slf4j
@Intercepts({
        @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class}),
        @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class}),
        @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class, CacheKey.class, BoundSql.class})
})
public class SqlLoggingInterceptor implements Interceptor {

    private static String DB_TYPE = "";

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        setDbType();
        // 获取 MappedStatement
        MappedStatement mappedStatement = null;
        Object parameter = null;

        if (invocation.getMethod().getName().equals("query")) {
            mappedStatement = (MappedStatement) invocation.getArgs()[0];
            parameter = invocation.getArgs()[1];
        } else if (invocation.getMethod().getName().equals("update")) {
            mappedStatement = (MappedStatement) invocation.getArgs()[0];
            parameter = invocation.getArgs()[1];
        }

        if (mappedStatement != null) {
            SqlCommandType sqlCommandType = mappedStatement.getSqlCommandType();
            BoundSql boundSql = mappedStatement.getBoundSql(parameter);
            String sql = boundSql.getSql();

            // 👇 重点：判断是否为 INSERT
//            if (SqlCommandType.INSERT == sqlCommandType) {
//                log.warn("🔍 拦截到 INSERT 语句: {}", sql);
//
//                if (StringUtils.isEmpty(DB_TYPE)) {
//                    DB_TYPE = mappedStatement.getConfiguration().getVariables().getProperty("dbType", DbType.MYSQL.getDb());
//                }
//            }
        }

        // 继续执行原方法
        return invocation.proceed();
    }

    private void setDbType() {
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
        // 可选：读取配置
    }
}