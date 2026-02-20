package com.idle.user.controller;


import com.idle.common.domain.R;
import com.idle.common.exception.BadRequestException;
import com.idle.common.utils.BeanUtils;
import com.idle.common.utils.CollUtils;
import com.idle.common.utils.UserContext;
import com.idle.user.domain.dto.AddressDTO;
import com.idle.user.domain.po.Address;
import com.idle.user.service.IAddressService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/addresses")
@RequiredArgsConstructor
@Api(tags = "收货地址管理接口")
public class AddressController {

    private final IAddressService addressService;
    private Long userId;

    @ApiOperation("根据id查询地址")
    @GetMapping("{addressId}")
    public R<AddressDTO> findAddressById(@ApiParam("地址id") @PathVariable("addressId") Long id) {
        // 1.根据id查询
        Address address = addressService.getById(id);
        // 2.判断当前用户
        Long userId = UserContext.getUser();
        if(!address.getUserId().equals(userId)){
            throw new BadRequestException("地址不属于当前登录用户");
        }
        return R.ok(BeanUtils.copyBean(address, AddressDTO.class));
    }
    @ApiOperation("查询当前用户地址列表")
    @GetMapping
    public R<List<AddressDTO>> findMyAddresses() {
        // 1.查询列表
        List<Address> list = addressService.query().eq("user_id",UserContext.getUser()).list();
        // 2.判空
        if (CollUtils.isEmpty(list)) {
            return R.ok(CollUtils.emptyList());
        }
        // 3.转vo
        return R.ok(BeanUtils.copyList(list, AddressDTO.class));
    }
}
