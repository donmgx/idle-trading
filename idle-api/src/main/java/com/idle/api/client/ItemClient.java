package com.idle.api.client;

import com.idle.api.client.fallback.ItemClientFallBackFactory;
import com.idle.api.config.DefaultFeignConfig;
import com.idle.api.dto.ItemDTO;
import com.idle.api.dto.OrderDetailDTO;
import com.idle.common.domain.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;

@FeignClient(value = "item-service", fallbackFactory = ItemClientFallBackFactory.class,
configuration = DefaultFeignConfig.class)
public interface ItemClient {
    @GetMapping("/items")
    R<List<ItemDTO>> queryItemByIds(@RequestParam("ids") Collection<Long> ids);

    @PutMapping("/items/stock/deduct")
    void deductStock(List<OrderDetailDTO> items);

    @PutMapping("/items")
    R updateItem(@RequestBody ItemDTO item);

    @PutMapping("/items/lock/{id}")
    void lockItem(@PathVariable("id") Long id);

    @PutMapping("/items/unlock/{id}")
    void unlockItem(@PathVariable("id") Long id);
}
