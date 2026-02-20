package com.idle.trade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.idle.trade.damain.po.OrderDetail;

import java.util.List;


public interface IOrderDetailService extends IService<OrderDetail> {

    List<OrderDetail> getDetailByOrderId(Long orderId);
}
