package org.javaup.config;

import org.javaup.constant.Constant;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    /**
     * 队列名称后缀
     */
    private static final String QUEUE_SUFFIX = ".queue";

    @Value("${" + Constant.PREFIX_DISTINCTION_NAME + ":" + Constant.DEFAULT_PREFIX_DISTINCTION_NAME + "}")
    private String prefix;

    private String buildResourceName(String topic) {
        return prefix + "-" + topic;
    }
    // Spring Bean 名称用于 Java 应用内部的依赖注入，而 RabbitMQ 资源名称用于与 RabbitMQ 服务端进行通信。
    @Bean
    public TopicExchange userBehaviorExchange() {
        return new TopicExchange(buildResourceName(Constant.USER_BEHAVIOR_TOPIC));
    }
    // .queue从命名上区分交换机和队列
    /**
     * 用户行为消息队列
     */
    @Bean
    public Queue userBehaviorQueue() {

        String queueName = buildResourceName(
                Constant.USER_BEHAVIOR_TOPIC
        ) + QUEUE_SUFFIX;

        return new Queue(
                queueName,

                // 持久化队列
                true,

                // 非独占队列
                false,

                // 不自动删除
                false
        );
    }
    // *	匹配恰好一个单词（片段）
    //#	匹配零个或多个单词（片段）
    @Bean
    public Binding userBehaviorBinding(
            @Qualifier("userBehaviorQueue")
            Queue queue,
            @Qualifier("userBehaviorExchange")
            TopicExchange exchange) {

        return BindingBuilder
                .bind(queue)
                .to(exchange)
                .with("#");
    }
}
