package com.hmall.cart.mq;

import com.hmall.api.dto.mq.OrderCreateMessage;
import com.hmall.cart.config.RabbitMQConfig;
import com.hmall.cart.service.ICartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CartClearListener {
    private final ICartService cartService;
    /**
     * 监听 cart.clear.queue，清理指定用户购物车中的指定商品
     */
    @RabbitListener(queues = RabbitMQConfig.CART_CLEAR_QUEUE)
    public void onOrderCreate(OrderCreateMessage msg) {
        log.info("收到下单成功消息，userId={}, itemIds={}", msg.getUserId(), msg.getItemIds());
        if (msg.getUserId() == null || msg.getItemIds() == null || msg.getItemIds().isEmpty()) {
            log.warn("消息字段缺失，跳过");
            return;
        }
        cartService.removeByItemIds(msg.getUserId(), msg.getItemIds());
    }
}
