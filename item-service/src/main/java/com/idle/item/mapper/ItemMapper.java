package com.idle.item.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.idle.api.dto.OrderDetailDTO;
import com.idle.item.domain.po.Item;
import org.apache.ibatis.annotations.Update;

public interface ItemMapper extends BaseMapper<Item> {

    @Update("UPDATE item SET stock = stock - #{num} WHERE id = #{itemId}")
    void updateStock(OrderDetailDTO orderDetail);
}
