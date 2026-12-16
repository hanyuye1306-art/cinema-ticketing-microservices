/*
 * 所在模块：gouyan-movie。 包：com.gouyan.movie.config。
 * 文件职责：配置类，将项目需要的设置或框架对象接入 Spring。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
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

// 声明 Spring 配置类，使其被发现并处理其中的 Bean 定义；移除后需要其他注册入口。
@Configuration
// 启用 Spring 定时任务的处理；移除后 Scheduled 方法不会按计划自动触发。
@EnableScheduling
// 按配置项的值决定是否装配组件；移除后失去此配置开关。
@ConditionalOnProperty(name = "demo.schedule.enabled", havingValue = "true")
// public 允许其他类访问。与 ApplicationRunner 建立接口关系，供调用方按约定使用。
public class DemoScheduleConfiguration implements ApplicationRunner {
    // SCHEDULE_SQL 保存SCHEDULE_SQL，EncodedResource 类型。在 refresh 中使用。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final EncodedResource SCHEDULE_SQL = new EncodedResource(
            new ClassPathResource("demo/rolling-schedule.sql"), StandardCharsets.UTF_8);

    // jdbcTemplate 保存jdbcTemplate，JdbcTemplate 类型。在 refresh 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final JdbcTemplate jdbcTemplate;

    // allowedDatabase 保存allowedDatabase，String 文本，保留字符形式。在 refresh 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final String allowedDatabase;

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 jdbcTemplate（jdbcTemplate，JdbcTemplate），allowedDatabase（allowedDatabase，String）。
    // 参数 allowedDatabase 上的 @Value。从 Spring 配置注入值，冒号后的内容是缺省值；移除后这里不再从配置取值。
    public DemoScheduleConfiguration(JdbcTemplate jdbcTemplate,
                                     @Value("${demo.schedule.allowed-database:movie}") String allowedDatabase) {
        this.jdbcTemplate = jdbcTemplate;
        this.allowedDatabase = allowedDatabase;
    }

    // 执行入口流程。参数 args（启动参数，ApplicationArguments）。返回 void（无结果值）。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public void run(ApplicationArguments args) {
        refresh();
    }

    // refresh。方法中调用 jdbcTemplate.execute、connection.createStatement、statement.executeQuery、database.next、allowedDatabase.equals。返回 void（无结果值）。
    // 让 Spring 按注解中的时间配置调用方法；移除后保留方法本身，但取消自动调度。
    @Scheduled(cron = "0 0 * * * *", zone = "Asia/Shanghai")
    public void refresh() {
        jdbcTemplate.execute((ConnectionCallback<Void>) connection -> {
            try (Statement statement = connection.createStatement()) {
                try (ResultSet database = statement.executeQuery("SELECT DATABASE()")) {
                    // if 检查 (!database.next() || !allowedDatabase.equals(database.getString(1)))，成立时抛出异常并中断本次处理。
                    if (!database.next() || !allowedDatabase.equals(database.getString(1))) {
                        throw new IllegalStateException("滚动排片要求当前数据源连接数据库 " + allowedDatabase);
                    }
                }
                // The lock belongs to this connection and serializes Movie-A and Movie-B.
                try (ResultSet lock = statement.executeQuery("SELECT GET_LOCK(CONCAT(DATABASE(), '.rolling_schedule'), 30)")) {
                    // if 检查 (!lock.next() || lock.getInt(1) != 1)，成立时抛出异常并中断本次处理。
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
