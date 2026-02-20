package com.idle.trade.listener;

import com.idle.api.constant.RabbitConstant;
import com.idle.api.po.Order;
import com.idle.trade.service.IOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaySuccessRabbitMQListener {
    private final IOrderService orderService;

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = RabbitConstant.TRADE_PAY_SUCCESS_QUEUE, durable = "true"),
            exchange = @Exchange(name = RabbitConstant.PAY_EXCHANGE),
            key = RabbitConstant.PAY_SUCCESS_ROUTING_KEY
    ))
    public void listenPaySuccess(Long orderId) {
        log.info("监听到订单支付成功的消息，开始更新数据库，订单id：{}", orderId);
        try {
            Order order = orderService.getById(orderId);
            if (order == null || order.getStatus() != 1) {
                log.info("数据库更新失败，无该订单或订单状态错误，订单id：{}", orderId);
                return;
            }
            orderService.markOrderPaySuccess(orderId);
        } catch (Exception e) {
            log.error("数据库更新失败，订单id：{}", orderId);
        }
        log.info("数据库更新成功，订单id：{}", orderId);
    }
}
