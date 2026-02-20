package com.idle.api.constant;

public class RabbitConstant {
    public static final String ORDER_TIMEOUT_EXCHANGE = "order.timeout.exchange";
    public static final String ORDER_TIMEOUT_QUEUE = "order.timeout.queue";
    public static final String ORDER_TIMEOUT_ROUTING_KEY = "order.timeout";
    public static final String PAY_EXCHANGE = "pay.direct";
    public static final String PAY_SUCCESS_ROUTING_KEY = "pay.success";
    public static final String TRADE_PAY_SUCCESS_QUEUE = "trade.pay.success.queue";
    public static final String ITEM_EXCHANGE = "item.direct";
    public static final String ITEM_SAVE_QUEUE = "item.save.queue";
    public static final String ITEM_SAVE_ROUTING_KEY = "item.save";
}
