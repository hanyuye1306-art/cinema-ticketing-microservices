package com.gouyan.movie.config;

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
    private static final String DEMO_DATABASE = "movie_demo";
    private static final EncodedResource SCHEDULE_SQL = new EncodedResource(
            new ClassPathResource("demo/rolling-schedule.sql"), StandardCharsets.UTF_8);

    private final JdbcTemplate jdbcTemplate;

    public DemoScheduleConfiguration(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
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
                    database.next();
                    if (!DEMO_DATABASE.equals(database.getString(1))) {
                        throw new IllegalStateException("演示排片只能在独立的 movie_demo 数据库中启用");
                    }
                }
                // The lock belongs to this connection and serializes Movie-A and Movie-B.
                try (ResultSet lock = statement.executeQuery("SELECT GET_LOCK('movie_demo.rolling_schedule', 30)")) {
                    if (!lock.next() || lock.getInt(1) != 1) {
                        throw new IllegalStateException("无法取得演示排片刷新锁");
                    }
                }
                try {
                    ScriptUtils.executeSqlScript(connection, SCHEDULE_SQL);
                } finally {
                    statement.execute("SELECT RELEASE_LOCK('movie_demo.rolling_schedule')");
                }
            }
            return null;
        });
    }
}
