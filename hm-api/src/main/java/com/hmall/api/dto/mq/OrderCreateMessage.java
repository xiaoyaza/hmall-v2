package com.hmall.api.dto.mq;

import lombok.Data;

import java.util.List;

/**
 * 下单成功消息，trade → cart
 * cart-service 收到后清理指定用户购物车中的指定商品
 */
@Data
public class OrderCreateMessage {
    /** 当前登录用户 id（从 UserContext 取） */
    private Long userId;
    /** 下单的商品 id 列表 */
    private List<Long> itemIds;
}
