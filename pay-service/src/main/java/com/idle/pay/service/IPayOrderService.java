package com.idle.pay.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.idle.pay.domain.dto.PayApplyDTO;
import com.idle.pay.domain.dto.PayOrderFormDTO;
import com.idle.pay.domain.po.PayOrder;


public interface IPayOrderService extends IService<PayOrder> {

    String applyPayOrder(PayApplyDTO applyDTO);

    void tryPayOrderByBalance(PayOrderFormDTO payOrderFormDTO);
}
