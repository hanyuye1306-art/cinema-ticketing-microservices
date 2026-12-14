package com.gouyan.movie.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.nio.charset.StandardCharsets;
import java.sql.ResultSet;
import java.sql.Statement;

@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "demo.schedule.enabled", havingValue = "true")
public class DemoScheduleConfiguration implements ApplicationRunner {
    private static final EncodedResource SCHEDULE_SQL = new EncodedResource(
            new ClassPathResource("demo/rolling-schedule.sql"), StandardCharsets.UTF_8);

    private final JdbcTemplate jdbcTemplate;

    private final String allowedDatabase;

    public DemoScheduleConfiguration(JdbcTemplate jdbcTemplate,
                                     @Value("${demo.schedule.allowed-database:movie}") String allowedDatabase) {
        this.jdbcTemplate = jdbcTemplate;
        this.allowedDatabase = allowedDatabase;
    }

    @Override
    public void run(ApplicationArguments args) {
        refresh();
    }

    @Scheduled(cron = "0 0 * * * *", zone = "Asia/Shanghai")
    public void refresh() {
        jdbcTemplate.execute((ConnectionCallback<Void>) connection -> {
            try (Statement statement = connection.createStatement()) {
                try (ResultSet database = statement.executeQuery("SELECT DATABASE()")) {
                    if (!database.next() || !allowedDatabase.equals(database.getString(1))) {
                        throw new IllegalStateException("滚动排片要求当前数据源连接数据库 " + allowedDatabase);
                    }
                }
                // The lock belongs to this connection and serializes Movie-A and Movie-B.
                try (ResultSet lock = statement.executeQuery("SELECT GET_LOCK(CONCAT(DATABASE(), '.rolling_schedule'), 30)")) {
                    if (!lock.next() || lock.getInt(1) != 1) {
                        throw new IllegalStateException("无法取得演示排片刷新锁");
                    }
                }
                try {
                    ScriptUtils.executeSqlScript(connection, SCHEDULE_SQL);
                } finally {
                    statement.execute("SELECT RELEASE_LOCK(CONCAT(DATABASE(), '.rolling_schedule'))");
                }
            }
            return null;
        });
    }
}
