
package com.idle.api.client.fallback;

import com.idle.api.client.PayClient;
import com.idle.api.dto.PayOrderDTO;
import com.idle.common.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;

@Slf4j
public class PayClientFallback implements FallbackFactory<PayClient> {
    @Override
    public PayClient create(Throwable cause) {
        return new PayClient() {
            @Override
            public R<PayOrderDTO> queryPayOrderByBizOrderNo(Long id) {
                return null;
            }
        };
    }
}