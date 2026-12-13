package com.qianzhipeng;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * HomeHub 应用入口。
 * <p>
 * 位于根包 {@code com.qianzhipeng}，因此会自动扫描：
 * <ul>
 *     <li>{@code com.qianzhipeng.meal}：点餐/抽奖业务</li>
 *     <li>{@code com.qianzhipeng.video}：视频通话信令</li>
 *     <li>{@code com.qianzhipeng.common}：JWT、异常处理等共享代码</li>
 *     <li>{@code com.qianzhipeng.config}：Web / WebSocket 配置</li>
 * </ul>
 * MyBatis 的 {@code @Mapper} 接口同样会在 {@code com.qianzhipeng} 范围内自动注册。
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
