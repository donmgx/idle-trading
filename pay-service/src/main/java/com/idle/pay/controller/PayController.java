package com.idle.pay.controller;

import com.idle.api.dto.PayOrderDTO;
import com.idle.common.domain.R;
import com.idle.common.exception.BizIllegalException;
import com.idle.common.utils.BeanUtils;
import com.idle.pay.domain.dto.PayApplyDTO;
import com.idle.pay.domain.dto.PayOrderFormDTO;
import com.idle.pay.domain.po.PayOrder;
import com.idle.pay.enums.PayType;
import com.idle.pay.service.IPayOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Api(tags = "支付相关接口")
@RestController
@RequestMapping("pay-orders")
@RequiredArgsConstructor
public class PayController {

    private final IPayOrderService payOrderService;

    @ApiOperation("生成支付单")
    @PostMapping
    public R<String> applyPayOrder(@RequestBody PayApplyDTO applyDTO){
        if(!PayType.APP.equalsValue(applyDTO.getPayType())){
            // 目前只支持余额支付
            throw new BizIllegalException("抱歉，目前只支持余额支付");
        }
        return R.ok(payOrderService.applyPayOrder(applyDTO));
    }

    @ApiOperation("尝试基于用户余额支付")
    @ApiImplicitParam(value = "支付单id", name = "id")
    @PostMapping("/try/{id}")
    public R tryPayOrderByBalance(@PathVariable("id") Long id, @RequestBody PayOrderFormDTO payOrderFormDTO){
        payOrderFormDTO.setId(id);
        payOrderService.tryPayOrderByBalance(payOrderFormDTO);
        return R.ok();
    }

    @ApiOperation("根据id查询支付单")
    @GetMapping("/biz/{id}")
    public R<PayOrderDTO> queryPayOrderByBizOrderNo(@PathVariable("id") Long id){
        PayOrder payOrder = payOrderService.lambdaQuery().eq(PayOrder::getBizOrderNo, id).one();
        return R.ok(BeanUtils.copyBean(payOrder, PayOrderDTO.class));
    }
}
