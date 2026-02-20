package com.idle.item.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.idle.api.constant.RabbitConstant;
import com.idle.api.dto.ItemDTO;
import com.idle.api.dto.OrderDetailDTO;
import com.idle.common.exception.BizIllegalException;
import com.idle.common.utils.BeanUtils;
import com.idle.item.domain.po.Item;
import com.idle.item.mapper.ItemMapper;
import com.idle.item.service.IItemService;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ItemServiceImpl extends ServiceImpl<ItemMapper, Item> implements IItemService {
    private final RabbitTemplate rabbitTemplate;

    @Override
    @Transactional
    public void deductStock(List<OrderDetailDTO> items) {
        String sqlStatement = "com.idle.item.mapper.ItemMapper.updateStock";
        boolean r = false;
        try {
            r = executeBatch(items, (sqlSession, entity) -> sqlSession.update(sqlStatement, entity));
        } catch (Exception e) {
            throw new BizIllegalException("更新库存异常，可能是库存不足!", e);
        }
        if (!r) {
            throw new BizIllegalException("库存不足！");
        }
    }

    @Override
    public List<ItemDTO> queryItemByIds(Collection<Long> ids) throws InterruptedException {
        return BeanUtils.copyList(listByIds(ids), ItemDTO.class);
    }

    /*
     * 发布闲置
     * */
    @Override
    @GlobalTransactional
    public void publishItem(Long userId, ItemDTO itemDTO) {
        // DTO转PO
        Item item = BeanUtil.copyProperties(itemDTO, Item.class);

        // 强制绑定卖家信息
        item.setSellerId(userId);

        // 初始化闲置商品属性
        item.setStatus(1);
        item.setSold(0);
        item.setCommentCount(0);

        // 闲置商品库存，如果前端没传，默认设为 1
        if (item.getStock() == null) {
            item.setStock(1);
        }

        // 写入数据库
        save(item);

        // mq发消息，同步更新es
        try {
            rabbitTemplate.convertAndSend(RabbitConstant.ITEM_EXCHANGE,
                    RabbitConstant.ITEM_SAVE_ROUTING_KEY,
                    item.getId());
        } catch (Exception e) {
            log.error("发送商品上架消息失败，商品ID：{}，异常原因：{}", item.getId(), e.getMessage());
        }
    }

    /*
     * 锁定商品
     * */
    @Override
    @Transactional
    public void lockItem(Long id) {
        // 乐观锁 更新数据库
        boolean update = lambdaUpdate()
                .set(Item::getStatus, 3)
                .eq(Item::getId, id)
                .eq(Item::getStatus, 1)
                .update();
        if (!update) {
            // 更新失败代表被抢走
            throw new BizIllegalException("手慢了！商品已被抢购或下架");
        }
    }


    /*
     * 超时未支付，解锁商品
     * */
    @Override
    @Transactional
    public void unlockItem(Long id) {
        // 恢复为 上架
        boolean success = lambdaUpdate()
                .set(Item::getStatus, 1)
                .eq(Item::getId, id)
                .update();
    }

    /*
     * 获取我发布的
     * */
    @Override
    public List<ItemDTO> getMy(Long userId) {
        List<Item> items = lambdaQuery().eq(Item::getSellerId, userId).list();
        return BeanUtil.copyToList(items, ItemDTO.class);
    }


}
