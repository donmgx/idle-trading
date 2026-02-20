package com.idle.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.idle.trade.damain.po.OrderDetail;
import org.apache.ibatis.annotations.Select;

import java.util.List;


public interface OrderDetailMapper extends BaseMapper<OrderDetail> {

    @Select("select * from `hm-trade`.order_detail where order_id = #{orderId}")
    List<OrderDetail> getDetailByOrderId(Long orderId);
}
