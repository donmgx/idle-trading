package com.idle.trade.controller;


import com.idle.api.po.Order;
import com.idle.common.domain.PageDTO;
import com.idle.common.domain.PageQuery;
import com.idle.common.domain.R;
import com.idle.common.utils.BeanUtils;
import com.idle.trade.damain.dto.OrderFormDTO;
import com.idle.api.vo.OrderVO;
import com.idle.trade.service.IOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.*;

@Api(tags = "订单管理接口")
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final IOrderService orderService;

    @ApiOperation("根据id查询订单(返回VO)")
    @GetMapping("{id}")
    public R<OrderVO> queryOrderById(@Param("订单id") @PathVariable("id") Long orderId) {
        return R.ok(BeanUtils.copyBean(orderService.getById(orderId), OrderVO.class));
    }

    @ApiOperation("根据id查询订单(返回PO)")
    @GetMapping("/po/{id}")
    public Order getOrderById(@Param("订单id") @PathVariable("id") Long orderId) {
        return orderService.getById(orderId);
    }

    @ApiOperation("创建订单")
    @PostMapping
    public R<Long> createOrder(@RequestBody OrderFormDTO orderFormDTO) {
        return R.ok(orderService.createOrder(orderFormDTO));
    }

    @ApiOperation("标记订单已支付")
    @ApiImplicitParam(name = "orderId", value = "订单id", paramType = "path")
    @PutMapping("/{orderId}")
    public void markOrderPaySuccess(@PathVariable("orderId") Long orderId) {
        orderService.markOrderPaySuccess(orderId);
    }

    @ApiOperation("确认收货")
    @PutMapping("{id}/confirm")
    public R confirmReceipt(@PathVariable("id") Long id) {
        orderService.confirmReceipt(id);
        return R.ok();
    }

    @ApiOperation("卖家发货")
    @PutMapping("/{id}/delivery")
    public R<Void> delivery(@PathVariable("id") Long id) {
        orderService.delivery(id);
        return R.ok();
    }

    @ApiOperation("查询我买到的订单")
    @GetMapping("/buy")
    public R<PageDTO<OrderVO>> queryMyBuyingOrders(PageQuery query) {
        return R.ok(orderService.queryMyBuyingOrders(query));
    }

    @ApiOperation("查询我卖出的订单")
    @GetMapping("/sell")
    public R<PageDTO<OrderVO>> queryMySellingOrders(PageQuery query) {
        return R.ok(orderService.queryMySellingOrders(query));
    }

    @ApiOperation("申请退款(取消订单)")
    @PutMapping("/{id}/refund")
    public R refundOrder(@PathVariable("id") Long id) {
        orderService.refundOrder(id);
        return R.ok();
    }
}
