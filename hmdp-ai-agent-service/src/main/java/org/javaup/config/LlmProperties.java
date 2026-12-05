package org.javaup.config;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Data
@Component
@Validated
// 将 Spring Boot 外部配置中以 llm 为前缀的属性，批量绑定到当前 Java 对象的对应字段。
@ConfigurationProperties(prefix = "llm")
public class LlmProperties {
    private String baseUrl = "https://api.deepseek.com";

    @ToString.Exclude
    private String apiKey;

    private String model = "deepseek-chat";

    @Positive
    private int maxTokens = 2000;

    @DecimalMin("0.0")
    @DecimalMax("0.5")
    private double temperature = 0.3;
    private Duration timeout = Duration.ofSeconds(30);
}
