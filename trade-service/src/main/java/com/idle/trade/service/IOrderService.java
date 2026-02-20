package com.idle.trade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.idle.api.po.Order;
import com.idle.api.vo.OrderVO;
import com.idle.common.domain.PageDTO;
import com.idle.common.domain.PageQuery;
import com.idle.trade.damain.dto.OrderFormDTO;


public interface IOrderService extends IService<Order> {

    Long createOrder(OrderFormDTO orderFormDTO);

    void markOrderPaySuccess(Long orderId);

    void cancelOrder(Long orderId);

    void confirmReceipt(Long id);

    PageDTO<OrderVO> queryMyBuyingOrders(PageQuery query);

    PageDTO<OrderVO> queryMySellingOrders(PageQuery query);

    void refundOrder(Long id);

    void delivery(Long id);
}
