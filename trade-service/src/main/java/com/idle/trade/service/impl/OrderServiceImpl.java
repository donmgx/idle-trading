package com.idle.trade.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.idle.api.client.ItemClient;
import com.idle.api.client.UserClient;
import com.idle.api.constant.RabbitConstant;
import com.idle.api.dto.ItemDTO;
import com.idle.api.dto.OrderDetailDTO;
import com.idle.api.po.Order;
import com.idle.api.po.User;
import com.idle.api.vo.OrderVO;
import com.idle.common.domain.PageDTO;
import com.idle.common.domain.PageQuery;
import com.idle.common.domain.R;
import com.idle.common.exception.BadRequestException;
import com.idle.common.exception.BizIllegalException;
import com.idle.common.utils.CollUtils;
import com.idle.common.utils.UserContext;
import com.idle.trade.damain.dto.OrderFormDTO;
import com.idle.trade.damain.po.OrderDetail;
import com.idle.trade.mapper.OrderMapper;
import com.idle.trade.service.IOrderDetailService;
import com.idle.trade.service.IOrderService;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements IOrderService {

    private final ItemClient itemClient;
    private final IOrderDetailService detailService;

    private final UserClient userClient;

    private final RabbitTemplate rabbitTemplate;

    /*
     * 创建订单
     * */
    @Override
    @GlobalTransactional
    public Long createOrder(OrderFormDTO orderFormDTO) {
        // 获取当前用户
        Long userId = UserContext.getUser();
        // 1.订单数据
        Order order = new Order();
        // 1.1.查询商品
        List<OrderDetailDTO> detailDTOS = orderFormDTO.getDetails();
        if (detailDTOS.size() != 1) {
            throw new BadRequestException("闲置交易一次只能购买一件商品");
        }

        //Long itemId = detailDTOS.get(0).getItemId();
        // 1.2.获取商品id和数量的Map
        Map<Long, Integer> itemNumMap = detailDTOS.stream()
                .collect(Collectors.toMap(OrderDetailDTO::getItemId, OrderDetailDTO::getNum));
        Set<Long> itemIds = itemNumMap.keySet();
        // 1.3.查询商品
        R<List<ItemDTO>> r = itemClient.queryItemByIds(itemIds);
        if (!r.success()) {
            throw new BizIllegalException("商品信息查询失败: " + r.getMsg());
        }
        List<ItemDTO> items = r.getData();
        if (items == null || items.size() < itemIds.size()) {
            throw new BadRequestException("商品不存在");
        }

        // 安全检验，不能买自己的东西
        for (ItemDTO item : items) {
            if (item.getSellerId().equals(userId)) {
                throw new BizIllegalException("不能购买自己发布的商品");
            }
        }

        // 1.4.基于商品价格、购买数量计算商品总价：totalFee
        int total = 0;
        for (ItemDTO item : items) {
            total += item.getPrice() * itemNumMap.get(item.getId());
        }
        order.setTotalFee(total);
        // 1.5.其它属性
        order.setPaymentType(orderFormDTO.getPaymentType());
        order.setUserId(userId);
        order.setSellerId(items.get(0).getSellerId());
        order.setStatus(1);
        order.setAddress(orderFormDTO.getAddress());
        order.setPhone(orderFormDTO.getPhone());
        // 1.6.将Order写入数据库order表中
        save(order);

        // 2.保存订单详情
        List<OrderDetail> details = buildDetails(order.getId(), items, itemNumMap);
        detailService.saveBatch(details);


        // 4.锁定商品
        try {
            for (ItemDTO item : items) {
                itemClient.lockItem(item.getId());
            }
        } catch (Exception e) {
            // 抛出异常触发回滚
            throw new BizIllegalException("下单失败：" + e.getMessage());
        }

        // 发送延迟消息，处理超时订单
        rabbitTemplate.convertAndSend(RabbitConstant.ORDER_TIMEOUT_EXCHANGE,
                RabbitConstant.ORDER_TIMEOUT_ROUTING_KEY,
                order.getId(),
                message -> {
                    message.getMessageProperties().setDelay(1000 * 60 * 10);
                    return message;
                }
        );

        return order.getId();
    }

    @Override
    public void markOrderPaySuccess(Long orderId) {
        Order order = new Order();
        order.setId(orderId);
        order.setStatus(2);
        order.setPayTime(LocalDateTime.now());
        updateById(order);
    }


    /*
     * 订单超时处理
     * */
    @Override
    public void cancelOrder(Long orderId) {
        // 1 标记订单为已支付
        Order order = getById(orderId);
        order.setStatus(5);

        // 远程调用，解锁商品
        // 获取该订单关联的商品ID
        List<OrderDetail> details = detailService
                .lambdaQuery()
                .eq(OrderDetail::getOrderId, orderId)
                .list();
        if (CollUtils.isNotEmpty(details)) {
            Long itemId = details.get(0).getItemId();
            // 恢复为上架状态
            itemClient.unlockItem(itemId);
        }
    }


    /*
     * 确认收货
     * */
    @Override
    @GlobalTransactional
    public void confirmReceipt(Long orderId) {
        // 获取当前用户
        Long userId = UserContext.getUser();
        // 校验订单：判断订单是否存在
        Order order = getById(orderId);
        if (order == null) {
            throw new BizIllegalException("订单不存在");
        }
        // 校验身份：只有买家自己能确认收货
        if (!order.getUserId().equals(userId)) {
            throw new BizIllegalException("非法操作：您不是该订单的买家");
        }
        // 校验状态：只有"已发货(3)"或"已支付(2)"的状态才能确认
        if (order.getStatus() != 2 && order.getStatus() != 3) {
            throw new BizIllegalException("订单状态错误，无法确认收货");
        }

        // 可以确认收货
        // 修改订单状态
        Order updateOrder = new Order();
        updateOrder.setId(orderId);
        updateOrder.setStatus(4); // 确认收货
        updateOrder.setEndTime(LocalDateTime.now());
        updateOrder.setUpdateTime(LocalDateTime.now());
        updateById(updateOrder);

        try {
            // 打款给收款方
            userClient.addMoney(order.getSellerId(), order.getTotalFee());
            log.info("订单结算成功，已打款给卖家。订单ID: {}, 卖家ID: {}, 金额: {}",
                    orderId, order.getSellerId(), order.getTotalFee());
        } catch (Exception e) {
            log.error("订单结算失败，触发回滚。订单ID: {}", orderId, e);
            throw new RuntimeException("结算服务异常，交易回滚");
        }

    }

    @Override
    public PageDTO<OrderVO> queryMyBuyingOrders(PageQuery query) {
        Long userId = UserContext.getUser();
        Page<Order> page = lambdaQuery()
                .eq(Order::getUserId, userId)
                .orderByDesc(Order::getCreateTime)
                .page(query.toMpPage("create_time", false));

        // 转换VO
        List<OrderVO> vos = handleOrderVO(page.getRecords(), true);

        return new PageDTO<>(page.getTotal(), page.getPages(), vos);
    }

    @Override
    public PageDTO<OrderVO> queryMySellingOrders(PageQuery query) {
        Long userId = UserContext.getUser();
        Page<Order> page = lambdaQuery()
                .eq(Order::getSellerId, userId)
                .orderByDesc(Order::getCreateTime)
                .page(query.toMpPage("create_time", false));

        // 转换VO
        List<OrderVO> vos = handleOrderVO(page.getRecords(), false);

        return new PageDTO<>(page.getTotal(), page.getPages(), vos);
    }


    /*
     * 申请退款
     * */
    @Override
    @GlobalTransactional
    public void refundOrder(Long id) {
        // 查询订单
        Order order = getById(id);
        if (order == null) {
            throw new BizIllegalException("订单不存在");
        }
        // 判断订单是否属于本人
        Long userId = UserContext.getUser();
        if (!order.getUserId().equals(userId)) {
            throw new BizIllegalException("非法操作：您不是该订单的买家");
        }
        // 判断订单状态
        if (order.getStatus() != 2) {
            throw new BizIllegalException("当前订单无法直接退款，请联系卖家协商");
        }

        // 上架商品
        try {
            List<OrderDetail> detailList = detailService.lambdaQuery().eq(OrderDetail::getOrderId, order.getId()).list();
            if (!CollUtil.isEmpty(detailList)) {
                Long itemId = detailList.get(0).getItemId();
                itemClient.unlockItem(itemId);
            }
        } catch (Exception e) {
            log.error("退款失败：商品恢复异常", e);
            throw new BizIllegalException("退款失败，请稍后重试");
        }

        // 退款
        try {
            userClient.addMoney(order.getUserId(), order.getTotalFee());
            log.info("订单退款成功，资金已退回买家。订单ID: {}, 买家ID: {}, 金额: {}",
                    id, order.getUserId(), order.getTotalFee());
        } catch (Exception e) {
            log.error("退款失败：商品恢复异常", e);
            throw new BizIllegalException("退款失败，请稍后重试");
        }
        // 修改订单状态
        Order updateOrder = new Order();
        updateOrder.setId(id);
        updateOrder.setUpdateTime(LocalDateTime.now());
        updateOrder.setCloseTime(LocalDateTime.now());
        updateOrder.setStatus(5);
        updateById(updateOrder);
    }


    /*
     * 发货
     * */
    @Override
    public void delivery(Long id) {
        // 1. 获取订单
        Order order = getById(id);
        if (order == null) {
            throw new BadRequestException("订单不存在");
        }

        // 2. 校验状态：必须是“已付款(2)”才能发货
        if (order.getStatus() != 2) {
            throw new BizIllegalException("订单状态异常，无法发货");
        }

        // 3. 更新状态为“已发货(3)”
        order.setStatus(3);
        order.setConsignTime(LocalDateTime.now()); // 发货时间
        updateById(order);
    }

    /**
     * 统一处理 VO 转换
     *
     * @param orders  订单列表
     * @param isBuyer true=我是买家(看卖家名), false=我是卖家(看买家名)
     */
    public List<OrderVO> handleOrderVO(List<Order> orders, boolean isBuyer) {
        if (CollUtil.isEmpty(orders)) {
            return Collections.emptyList();
        }
        // 获取所有orderId
        List<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toList());
        // 获取该订单中啥商品的详细信息
        List<OrderDetail> details = detailService.lambdaQuery()
                .in(OrderDetail::getOrderId, orderIds)
                .list();
        Map<Long, OrderDetail> detailMap = details.stream()
                .collect(Collectors
                        .toMap(OrderDetail::getOrderId,
                                d -> d,
                                (k1, k2) -> k1)
                );
        // 转化VO
        List<OrderVO> vos = new ArrayList<>();
        for (Order order : orders) {
            OrderVO orderVO = BeanUtil.copyProperties(order, OrderVO.class);
            // 补充商品信息
            OrderDetail detail = detailMap.get(order.getId());
            if (detail != null) {
                orderVO.setItemId(detail.getItemId());
                orderVO.setItemName(detail.getName());
                orderVO.setItemImage(detail.getImage());
            }

            // 设置交易对方的名称
            Long targetUserId = isBuyer ? order.getSellerId() : order.getUserId();

            try {
                R<User> r = userClient.queryById(targetUserId);
                if (!r.success()) {
                    throw new BizIllegalException("用户信息查询失败: " + r.getMsg());
                }
                User user = r.getData();
                if (user != null) {
                    orderVO.setNickName(user.getUsername()); // 或 nickName
                } else {
                    orderVO.setNickName("未知用户");
                }
            } catch (Exception e) {
                orderVO.setNickName("用户异常");
            }

            vos.add(orderVO);
        }
        return vos;
    }


    private List<OrderDetail> buildDetails(Long orderId, List<ItemDTO> items, Map<Long, Integer> numMap) {
        List<OrderDetail> details = new ArrayList<>(items.size());
        for (ItemDTO item : items) {
            OrderDetail detail = new OrderDetail();
            detail.setName(item.getName());
            detail.setSpec(item.getSpec());
            detail.setPrice(item.getPrice());
            detail.setNum(numMap.get(item.getId()));
            detail.setItemId(item.getId());
            detail.setImage(item.getImage());
            detail.setOrderId(orderId);
            details.add(detail);
        }
        return details;
    }

}
