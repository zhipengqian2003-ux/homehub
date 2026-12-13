package com.qianzhipeng;

import com.qianzhipeng.meal.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

/**
 * Spring Boot 上下文冒烟测试：确认应用配置与依赖能正常加载。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MealApplicationTests {

    /**
     * 加载上下文，并简单验证 User 实体的 Lombok getter/setter 可用。
     */
    @Test
    void contextLoads() {
        User uer=new User();
        uer.setUsername("admin");
        uer.setPassword("admin");
        uer.setCreatedAt(LocalDateTime.of(2026,10,3,18,23,45));
        System.out.println(uer.toString());
    }

}
