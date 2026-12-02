package com.tingbaby.memories;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 应用启动入口。
 * @SpringBootApplication = 三个注解合一：
 *   @Configuration        本类是配置类
 *   @EnableAutoConfiguration   按类路径自动装配（见到 MySQL 驱动+MyBatis-Plus 就自动配数据源）
 *   @ComponentScan        从本类所在包向下扫描所有 @Component/@Service/@Controller
 */
@SpringBootApplication
public class MemoriesApplication {

    public static void main(String[] args) {
        SpringApplication.run(MemoriesApplication.class, args);
    }
}