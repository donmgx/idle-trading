package com.idle.api.client;

import com.idle.api.client.fallback.PayClientFallback;
import com.idle.api.dto.PayOrderDTO;
import com.idle.common.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(value = "pay-service", fallbackFactory = PayClientFallback.class)
public interface PayClient {
    /**
     * 根据交易订单id查询支付单
     * @param id 业务订单id
     * @return 支付单信息
     */
    @GetMapping("/pay-orders/biz/{id}")
    R<PayOrderDTO> queryPayOrderByBizOrderNo(@PathVariable("id") Long id);
}