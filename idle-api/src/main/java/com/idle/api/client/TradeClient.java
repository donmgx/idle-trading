package com.idle.api.client;

import com.idle.api.po.Order;
import com.idle.api.vo.OrderVO;
import com.idle.common.domain.R;
import org.apache.ibatis.annotations.Param;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient("trade-service")
public interface TradeClient {

    @PutMapping("/orders/{orderId}")
    void markOrderPaySuccess(@PathVariable("orderId") Long orderId);

    @GetMapping("/orders/po/{id}")
    Order getOrderById(@Param("订单id") @PathVariable("id") Long orderId);

}
