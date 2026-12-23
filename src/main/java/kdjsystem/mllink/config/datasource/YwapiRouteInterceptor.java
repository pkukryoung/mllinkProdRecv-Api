package kdjsystem.mllink.config.datasource;

import java.util.Properties;

import org.apache.ibatis.cache.CacheKey;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Plugin;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

/**
 * B2BMallMapper(YWAPI_* 함수 13종) 실행 동안만 원본 연결을 쓰게 한다.
 * 트랜잭션이 없는 MyBatis 호출은 Executor.query 안에서 연결을 얻으므로 여기서 정한 대상이 적용된다.
 * (이미 트랜잭션으로 연결이 잡혀 있으면 그 연결을 그대로 쓴다)
 */
@Intercepts({
        @Signature(type = Executor.class, method = "query",
                args = { MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class }),
        @Signature(type = Executor.class, method = "query",
                args = { MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class, CacheKey.class, BoundSql.class }) })
public class YwapiRouteInterceptor implements Interceptor {
    static final String MAPPER_PREFIX = "kdjsystem.mllink.mapper.B2BMallMapper.";

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        MappedStatement statement = (MappedStatement) invocation.getArgs()[0];
        if (statement.getId() == null || !statement.getId().startsWith(MAPPER_PREFIX)) return invocation.proceed();
        boolean previous = DbRoute.enterYwapi();
        try {
            return invocation.proceed();
        } finally {
            DbRoute.restore(previous);
        }
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
    }
}
