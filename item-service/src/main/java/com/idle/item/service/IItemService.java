package com.idle.item.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.idle.api.dto.ItemDTO;
import com.idle.api.dto.OrderDetailDTO;
import com.idle.item.domain.po.Item;

import java.util.Collection;
import java.util.List;

public interface IItemService extends IService<Item> {

    void deductStock(List<OrderDetailDTO> items);

    List<ItemDTO> queryItemByIds(Collection<Long> ids) throws InterruptedException;

    void publishItem(Long userId, ItemDTO itemDTO);

    void lockItem(Long id);

    void unlockItem(Long id);

    List<ItemDTO> getMy(Long userId);
}
