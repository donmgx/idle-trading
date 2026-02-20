package com.idle.user.controller;

import cn.hutool.core.bean.BeanUtil;
import com.idle.common.domain.R;
import com.idle.common.exception.BadRequestException;
import com.idle.common.utils.UserContext;
import com.idle.user.domain.dto.LoginFormDTO;
import com.idle.user.domain.po.User;
import com.idle.user.domain.vo.UserLoginVO;
import com.idle.user.domain.vo.UserVO;
import com.idle.user.service.IUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Api(tags = "用户相关接口")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final IUserService userService;

    @ApiOperation("用户登录接口")
    @PostMapping("login")
    public R<UserLoginVO> login(@RequestBody @Validated LoginFormDTO loginFormDTO) {
        return R.ok(userService.login(loginFormDTO));
    }

    @ApiOperation("获取当前用户信息")
    @GetMapping("/me")
    public R<UserVO> me() {
        Long userId = UserContext.getUser();
        User user = userService.getById(userId);
        if (user == null) {
            throw new BadRequestException("用户不存在");
        }
        UserVO userVO = BeanUtil.copyProperties(user, UserVO.class);

        return R.ok(userVO);
    }

    @ApiOperation("扣减余额")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pw", value = "支付密码"),
            @ApiImplicitParam(name = "amount", value = "支付金额")
    })
    @PutMapping("/money/deduct")
    public void deductMoney(@RequestParam("pw") String pw, @RequestParam("amount") Integer amount) {
        userService.deductMoney(pw, amount);
    }

    @ApiOperation("结算打款，增加用户余额")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "用户id"),
            @ApiImplicitParam(name = "amount", value = "支付金额")
    })
    @PutMapping("/{id}/money/add")
    public void addMoney(@PathVariable("id") Long id, @RequestParam("amount") Integer amount) {
        userService.addMoney(id, amount);
    }

    @ApiOperation("获取用户详情")
    @GetMapping("/{id}")
    public R<User> queryById(@PathVariable("id") Long id) {
        return R.ok(userService.getById(id));
    }


    @ApiOperation("更新用户信息")
    @PutMapping
    public R updateUserInfo(@RequestBody User user) {
        // 只允许改昵称和头像，且只能改自己的
        Long userId = UserContext.getUser();

        User update = new User();
        update.setId(userId);
        update.setNickname(user.getNickname());
        update.setIcon(user.getIcon());

        userService.updateById(update);
        return R.ok();
    }

}

