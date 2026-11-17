package com.qianzhipeng.meal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * meal 后端启动类。
 * <p>
 * 端口、数据库、MyBatis、JWT 等配置位于 {@code src/main/resources/application.yml}，
 * 依赖版本由 {@code pom.xml} 管理。
 */
@SpringBootApplication
public class MealApplication {

    /**
     * 应用入口。
     *
     * @param args 启动参数，可覆盖配置文件中的配置，例如 {@code --server.port=3000}
     */
    public static void main(String[] args) {
        SpringApplication.run(MealApplication.class, args);
    }

}
