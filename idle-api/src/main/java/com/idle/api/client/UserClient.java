package com.idle.api.client;

import com.idle.api.po.User;
import com.idle.common.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient("user-service")
public interface UserClient {
    @PutMapping("/users/money/deduct")
    void deductMoney(@RequestParam("pw") String pw, @RequestParam("amount") Integer amount);

    // 给卖家打款
    @PutMapping("/users/{id}/money/add")
    void addMoney(@PathVariable("id") Long id, @RequestParam("amount") Integer amount);

    @GetMapping("/users/{id}")
    R<User> queryById(@PathVariable("id") Long id);
}
