package com.joylink.order.service;

import java.util.UUID;

import org.springframework.stereotype.Component;

/** 生成 32 字符以内、无需保存计数器的订单号。 */
@Component
public class OrderNumberGenerator {

    public String generate() {
        // JL 前缀便于人工识别；30 个 UUID 十六进制字符满足唯一索引长度限制。
        return "JL" + UUID.randomUUID().toString().replace("-", "").substring(0, 30);
    }
}
