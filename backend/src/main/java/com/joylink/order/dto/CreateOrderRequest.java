package com.joylink.order.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** 从当前用户租赁车创建待支付订单的请求。 */
public record CreateOrderRequest(
        @NotNull @Positive Long addressId) {
}
