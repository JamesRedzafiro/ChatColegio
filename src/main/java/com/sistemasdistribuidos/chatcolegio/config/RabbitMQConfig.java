package com.sistemasdistribuidos.chatcolegio.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "chat.broker.type", havingValue = "rabbitmq")
public class RabbitMQConfig {

    public static final String CHAT_EXCHANGE = "chat.exchange";
    public static final String CHAT_MESSAGES_QUEUE = "chat.messages.queue";
    public static final String CHAT_MESSAGES_DLQ = "chat.messages.dlq";
    public static final String CHAT_ROUTING_KEY = "chat.message.created";

    @Bean
    public TopicExchange chatExchange() {
        return new TopicExchange(CHAT_EXCHANGE, true, false);
    }

    @Bean
    public Queue chatMessagesDlq() {
        return QueueBuilder.durable(CHAT_MESSAGES_DLQ).build();
    }

    @Bean
    public Queue chatMessagesQueue() {
        return QueueBuilder.durable(CHAT_MESSAGES_QUEUE)
                .withArgument("x-dead-letter-exchange", "")
                .withArgument("x-dead-letter-routing-key", CHAT_MESSAGES_DLQ)
                .build();
    }

    @Bean
    public Binding chatMessagesBinding(Queue chatMessagesQueue, TopicExchange chatExchange) {
        return BindingBuilder.bind(chatMessagesQueue).to(chatExchange).with("chat.message.*");
    }
}
