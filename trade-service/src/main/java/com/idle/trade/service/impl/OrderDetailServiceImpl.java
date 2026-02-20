package com.idle.trade.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.idle.trade.damain.po.OrderDetail;
import com.idle.trade.mapper.OrderDetailMapper;
import com.idle.trade.service.IOrderDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class OrderDetailServiceImpl extends ServiceImpl<OrderDetailMapper, OrderDetail> implements IOrderDetailService {
    private final OrderDetailMapper orderDetailMapper;
    @Override
    public List<OrderDetail> getDetailByOrderId(Long orderId) {
        return orderDetailMapper.getDetailByOrderId(orderId);
    }

}
