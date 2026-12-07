package com.tingbaby.memories.config;

import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * author: suchao
 * date: 2026/12/04
 * JSON 序列化规则。用 Customizer 而不是自己 new ObjectMapper()：
 */
@Configuration
public class JacksonConfig {
    
    // 默认的日期-时间格式
    private static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    // 默认的日期格式
    private static final String DATE_PATTERN = "yyyy-MM-dd";

    // 改 Jackson 的默认序列化规则
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jacksonCustomizer() {
        return builder -> {
            // Long、基础类型 long 序列化为字符串，解决雪花ID精度丢失
            builder.serializerByType(Long.class, ToStringSerializer.instance);
            builder.serializerByType(Long.TYPE, ToStringSerializer.instance);

            // 单独指定时间类型的序列化器
            builder.serializerByType(
                LocalDateTime.class,
                    new LocalDateTimeSerializer(DateTimeFormatter.ofPattern(DATETIME_PATTERN))
            );
            builder.serializerByType(
                    LocalDate.class,
                    new LocalDateSerializer(DateTimeFormatter.ofPattern(DATE_PATTERN))
            );
        };
    }
}
