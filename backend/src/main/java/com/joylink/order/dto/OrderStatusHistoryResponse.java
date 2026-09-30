package com.joylink.order.dto;

import java.time.LocalDateTime;

/** 订单状态变更记录；顾客侧不暴露内部操作用户 ID。 */
public record OrderStatusHistoryResponse(
        long id,
        String fromStatus,
        String toStatus,
        String operatorType,
        String reason,
        LocalDateTime createdAt) {
}
