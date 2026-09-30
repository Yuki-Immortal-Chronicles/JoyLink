package com.joylink.order.dto;

/** 订单接口稳定错误响应。 */
public record OrderError(String code, String message) {
}
