package com.joylink.order.dto;

/** 订单创建时保存的收货地址快照。 */
public record OrderAddressResponse(
        String receiverName,
        String phone,
        String province,
        String city,
        String district,
        String detail,
        String postalCode) {
}
