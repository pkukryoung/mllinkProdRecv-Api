package kdjsystem.mllink.config.datasource;

import javax.sql.DataSource;

import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;

import com.zaxxer.hikari.HikariDataSource;

/**
 * 2026-12-11: 복제본(itsm2) 데이터 디스크 포화로 반영·복제가 밀려, 오래 걸리는 YWAPI 조회만 원본으로 보낸다.
 * - 기본 연결: 기존 spring.datasource(그대로)
 * - YWAPI 연결: mllink.ywapi-datasource.url 이 있을 때만 만든다(없으면 지금과 똑같이 기본 연결 하나만 쓴다)
 *   예) itsm3: jdbc:postgresql://149.202.61.64:6432/pgtest2_primary?prepareThreshold=0
 *       itsm2: jdbc:postgresql://127.0.0.1:6432/pgtest2_primary?prepareThreshold=0
 *   username/password 를 비우면 spring.datasource 값을 쓴다. 원본 부하를 막기 위해 풀 크기 기본 10.
 *   연결 대기 기본 10초(PgBouncer 가 해외 구간으로 원본 연결을 새로 맺을 때 2~3초 걸린다).
 */
@Configuration
public class YwapiDataSourceConfig {

    @Bean
    @Primary
    public DataSource dataSource(DataSourceProperties properties, Environment env) {
        // 기본 연결: Spring Boot 기본과 같게 spring.datasource + spring.datasource.hikari 로 만든다
        // (별도 빈으로 두면 DataSourceInitializerInvoker 와 순환 참조가 생겨 여기서 직접 만든다)
        HikariDataSource main = properties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
        Binder.get(env).bind("spring.datasource.hikari", Bindable.ofInstance(main));
        String url = env.getProperty("mllink.ywapi-datasource.url", "").trim();
        HikariDataSource ywapi = null;
        if (!url.isEmpty()) {
            ywapi = new HikariDataSource();
            ywapi.setPoolName("ywapi-primary");
            ywapi.setDriverClassName(main.getDriverClassName());
            ywapi.setJdbcUrl(url);
            ywapi.setUsername(env.getProperty("mllink.ywapi-datasource.username", main.getUsername()));
            ywapi.setPassword(env.getProperty("mllink.ywapi-datasource.password", main.getPassword()));
            ywapi.setMaximumPoolSize(env.getProperty("mllink.ywapi-datasource.maximum-pool-size", Integer.class, 10));
            ywapi.setMinimumIdle(0);
            ywapi.setConnectionTimeout(env.getProperty("mllink.ywapi-datasource.connection-timeout", Long.class, 10000L));
            ywapi.setIdleTimeout(60_000L);
            ywapi.setMaxLifetime(1_800_000L);
            ywapi.setInitializationFailTimeout(-1); // 원본에 못 붙어도 기동은 한다(조회 때 기본 연결로 대체)
            String schema = env.getProperty("mllink.ywapi-datasource.schema", main.getSchema() == null ? "" : main.getSchema());
            if (!schema.isEmpty()) ywapi.setSchema(schema);
        }
        return new YwapiRoutingDataSource(main, ywapi);
    }

    @Bean
    public YwapiRouteInterceptor ywapiRouteInterceptor() {
        return new YwapiRouteInterceptor();
    }
}
