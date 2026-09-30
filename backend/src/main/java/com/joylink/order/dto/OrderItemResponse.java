package com.joylink.order.dto;

import java.math.BigDecimal;

/** 订单条目及下单时的价格快照。 */
public record OrderItemResponse(
        long gameId,
        String gameName,
        BigDecimal dailyRent,
        BigDecimal deposit,
        BigDecimal rentSubtotal) {
}
