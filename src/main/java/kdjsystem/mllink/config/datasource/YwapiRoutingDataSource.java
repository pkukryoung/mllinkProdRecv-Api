package kdjsystem.mllink.config.datasource;

import java.sql.Connection;
import java.sql.SQLException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.jdbc.datasource.DelegatingDataSource;

import com.zaxxer.hikari.HikariDataSource;

/**
 * 기본 연결은 spring.datasource(복제본 PgBouncer). YWAPI 조회 중에만 원본 연결(ywapi)을 쓴다.
 * 원본 연결을 얻지 못하면 60초 동안 원본을 쓰지 않고 기본 연결로 조회한다(조회 자체는 실패시키지 않는다).
 */
public class YwapiRoutingDataSource extends DelegatingDataSource implements DisposableBean {
    private static final Logger LOG = LoggerFactory.getLogger(YwapiRoutingDataSource.class);
    private static final long SKIP_MILLIS = 60_000L;

    private final HikariDataSource main;
    private final HikariDataSource ywapi;
    private volatile long skipUntil;

    public YwapiRoutingDataSource(HikariDataSource main, HikariDataSource ywapi) {
        super(main);
        this.main = main;
        this.ywapi = ywapi;
    }

    @Override
    public Connection getConnection() throws SQLException {
        if (ywapi != null && DbRoute.ywapi() && System.currentTimeMillis() >= skipUntil) {
            try {
                return ywapi.getConnection();
            } catch (SQLException e) {
                skipUntil = System.currentTimeMillis() + SKIP_MILLIS;
                LOG.warn("[YWAPI] 원본 연결 실패 - 60초 동안 기본(복제본) 연결로 조회합니다: {}", e.getMessage());
            }
        }
        return super.getConnection();
    }

    @Override
    public void destroy() {
        if (ywapi != null) ywapi.close();
        main.close();
    }
}
