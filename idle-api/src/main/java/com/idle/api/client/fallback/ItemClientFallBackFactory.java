package com.idle.api.client.fallback;

import com.idle.api.client.ItemClient;
import com.idle.api.dto.ItemDTO;
import com.idle.api.dto.OrderDetailDTO;
import com.idle.common.domain.R;
import com.idle.common.utils.CollUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Slf4j
@Component
public class ItemClientFallBackFactory implements FallbackFactory<ItemClient> {
    @Override
    public ItemClient create(Throwable cause) {
        return new ItemClient() {
            // 失败处理
            @Override
            public R<List<ItemDTO>> queryItemByIds(Collection<Long> ids) {
                log.error("查询商品失败:{}",cause);
                return R.ok(CollUtils.emptyList());
            }

            @Override
            public void deductStock(List<OrderDetailDTO> items) {
                log.error("扣减商品库存失败:{}",cause);
                throw new RuntimeException(cause);
            }

            @Override
            public R updateItem(ItemDTO item) {
                log.error("更新商品失败:{}",cause);
                throw new RuntimeException(cause);
            }

            @Override
            public void lockItem(Long id) {
                log.error("锁定商品失败:{}",cause);
                throw new RuntimeException(cause);
            }

            @Override
            public void unlockItem(Long id) {
                log.error("解锁商品失败:{}",cause);
                throw new RuntimeException(cause);
            }
        };
    }

}