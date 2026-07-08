package com.hmall.trade.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    public static final String TRADE_EXCHANGE = "trade.topic";
    public static final String CART_CLEAR_QUEUE = "cart.clear.queue";
    public static final String ORDER_CREATE_KEY = "order.create";
    /** topic 类型交换机 */
    @Bean
    public TopicExchange tradeTopicExchange() {
        return new TopicExchange(TRADE_EXCHANGE, true, false); // durable=true, autoDelete=false
    }
    /** cart.clear.queue 队列 */
    @Bean
    public Queue cartClearQueue() {
        return new Queue(CART_CLEAR_QUEUE, true); // durable=true
    }
    /**
     * 队列绑定到交换机，BindingKey = order.create
     */
    @Bean
    public Binding cartClearBinding(Queue cartClearQueue, TopicExchange tradeTopicExchange) {
        return BindingBuilder.bind(cartClearQueue).to(tradeTopicExchange).with(ORDER_CREATE_KEY);
    }
}