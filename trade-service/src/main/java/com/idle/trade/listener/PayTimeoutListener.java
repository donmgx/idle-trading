package com.idle.trade.listener;

import com.idle.api.client.PayClient;
import com.idle.api.dto.PayOrderDTO;
import com.idle.api.constant.RabbitConstant;
import com.idle.api.po.Order;
import com.idle.common.domain.R;
import com.idle.common.exception.BizIllegalException;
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
public class PayTimeoutListener {
    private final IOrderService orderService;
    private final PayClient payClient;

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = RabbitConstant.ORDER_TIMEOUT_QUEUE, durable = "true"),
            exchange = @Exchange(name = RabbitConstant.ORDER_TIMEOUT_EXCHANGE),
            key = RabbitConstant.ORDER_TIMEOUT_ROUTING_KEY
    ))
    public void payTimeoutHandle(Long orderId) {
        log.info("开始处理超时支付消息,订单id:{}", orderId);
        // 查询订单
        Order order = orderService.getById(orderId);
        // 判断订单支付状态
        if (order == null || order.getStatus() != 1) {
            // 如果没有该订单或者支付状态不为未支付，无需处理
            return;
        }
        // 未支付，查看支付流水状态
        R<PayOrderDTO> r = payClient.queryPayOrderByBizOrderNo(orderId);
        if (!r.success()) {
            throw new BizIllegalException("支付信息查询失败: " + r.getMsg());
        }
        PayOrderDTO payOrderDTO = r.getData();
        if (payOrderDTO != null || payOrderDTO.getStatus() == 3) {
            // 已支付，更新订单状态
            orderService.markOrderPaySuccess(orderId);
        } else {
            // 订单为空或未支付，说明真的未支付，超时处理
            orderService.cancelOrder(orderId);
        }


    }
}
