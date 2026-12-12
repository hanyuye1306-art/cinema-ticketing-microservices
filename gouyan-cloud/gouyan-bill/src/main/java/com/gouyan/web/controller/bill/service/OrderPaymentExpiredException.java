package com.gouyan.web.controller.bill.service;

public class OrderPaymentExpiredException extends RuntimeException {
    public OrderPaymentExpiredException() {
        super("订单已超过15分钟支付时限，请重新下单");
    }
}
