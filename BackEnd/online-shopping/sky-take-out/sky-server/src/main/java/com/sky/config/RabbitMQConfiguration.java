package com.sky.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitMQConfiguration {

    @Value("${sky.order.timeout-minutes:1}")
    private Integer orderTimeoutMinutes;

    @Value("${sky.rabbitmq.order-delay-queue:order.delay.queue}")
    private String orderDelayQueueName;

    @Value("${sky.rabbitmq.order-delay-exchange:order.delay.exchange}")
    private String orderDelayExchangeName;

    @Value("${sky.rabbitmq.order-delay-routing-key:order.delay.routing.key}")
    private String orderDelayRoutingKey;

    @Value("${sky.rabbitmq.order-dead-letter-queue:order.dead.letter.queue}")
    private String orderDeadLetterQueueName;

    @Value("${sky.rabbitmq.order-dead-letter-exchange:order.dead.letter.exchange}")
    private String orderDeadLetterExchangeName;

    @Value("${sky.rabbitmq.order-dead-letter-routing-key:order.dead.letter.routing.key}")
    private String orderDeadLetterRoutingKey;

    @Value("${sky.rabbitmq.order-create-queue:order.create.queue}")
    private String orderCreateQueueName;

    @Value("${sky.rabbitmq.order-create-exchange:order.create.exchange}")
    private String orderCreateExchangeName;

    @Value("${sky.rabbitmq.order-create-routing-key:order.create.routing.key}")
    private String orderCreateRoutingKey;

    @Bean
    public Queue orderDelayQueue() {
        long ttlMillis = orderTimeoutMinutes.longValue() * 60 * 1000;
        return QueueBuilder.durable(orderDelayQueueName)
                .withArgument("x-dead-letter-exchange", orderDeadLetterExchangeName)
                .withArgument("x-dead-letter-routing-key", orderDeadLetterRoutingKey)
                .withArgument("x-message-ttl", ttlMillis)
                .build();
    }

    @Bean
    public Queue orderDeadLetterQueue() {
        return QueueBuilder.durable(orderDeadLetterQueueName).build();
    }

    @Bean
    public Queue orderCreateQueue() {
        return QueueBuilder.durable(orderCreateQueueName).build();
    }

    @Bean
    public DirectExchange orderDelayExchange() {
        return new DirectExchange(orderDelayExchangeName);
    }

    @Bean
    public DirectExchange orderDeadLetterExchange() {
        return new DirectExchange(orderDeadLetterExchangeName);
    }

    @Bean
    public DirectExchange orderCreateExchange() {
        return new DirectExchange(orderCreateExchangeName);
    }

    @Bean
    public Binding orderDelayBinding() {
        return BindingBuilder.bind(orderDelayQueue())
                .to(orderDelayExchange())
                .with(orderDelayRoutingKey);
    }

    @Bean
    public Binding orderDeadLetterBinding() {
        return BindingBuilder.bind(orderDeadLetterQueue())
                .to(orderDeadLetterExchange())
                .with(orderDeadLetterRoutingKey);
    }

    @Bean
    public Binding orderCreateBinding() {
        return BindingBuilder.bind(orderCreateQueue())
                .to(orderCreateExchange())
                .with(orderCreateRoutingKey);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMandatory(true);
        return template;
    }
}
