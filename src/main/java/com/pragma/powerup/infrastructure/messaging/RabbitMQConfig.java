package com.pragma.powerup.infrastructure.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitMQConfig {
  public static final String ORDERS_EXCHANGE = "powerup.orders";
  public static final String ORDERS_STATUS_CHANGED_KEY = "orders.status.changed";
  public static final String MSG_STATUS_CHANGED_QUEUE = "messaging.orders.status.changed";
  public static final String DLX = ORDERS_EXCHANGE + ".dlx";
  public static final String DLQ = MSG_STATUS_CHANGED_QUEUE + ".dlq";

  @Bean
  public TopicExchange ordersExchange() {
    return new TopicExchange(ORDERS_EXCHANGE);
  }

  @Bean
  public Queue messagingStatusChangedQueue() {
    return QueueBuilder.durable(MSG_STATUS_CHANGED_QUEUE)
        .withArgument("x-dead-letter-exchange", DLX)
        .withArgument("x-dead-letter-routing-key", ORDERS_STATUS_CHANGED_KEY)
        .build();
  }

  @Bean
  public Binding statusChangedBinding() {
    return BindingBuilder.bind(messagingStatusChangedQueue())
        .to(ordersExchange())
        .with(ORDERS_STATUS_CHANGED_KEY);
  }

  @Bean
  public TopicExchange deadLetterExchange() {
    return new TopicExchange(DLX);
  }

  @Bean
  public Queue deadLetterQueue() {
    return QueueBuilder.durable(DLQ).build();
  }

  @Bean
  public Binding deadLetterBinding() {
    return BindingBuilder.bind(deadLetterQueue())
        .to(deadLetterExchange())
        .with(ORDERS_STATUS_CHANGED_KEY);
  }

  @Bean
  public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
    return new Jackson2JsonMessageConverter();
  }

  @Bean
  public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
      ConnectionFactory connectionFactory, Jackson2JsonMessageConverter messageConverter) {
    SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
    factory.setConnectionFactory(connectionFactory);
    factory.setMessageConverter(messageConverter);
    factory.setDefaultRequeueRejected(false);
    return factory;
  }

  @Bean
  public RabbitTemplate rabbitTemplate(
      ConnectionFactory connectionFactory, Jackson2JsonMessageConverter messageConverter) {
    RabbitTemplate template = new RabbitTemplate(connectionFactory);
    template.setMessageConverter(messageConverter);
    return template;
  }
}
