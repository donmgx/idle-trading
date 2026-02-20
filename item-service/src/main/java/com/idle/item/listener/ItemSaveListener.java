package com.idle.item.listener;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.idle.api.constant.RabbitConstant;
import com.idle.item.domain.po.Item;
import com.idle.item.domain.po.ItemDoc;
import com.idle.item.service.IItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.xcontent.XContentType;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class ItemSaveListener {
    private final RestHighLevelClient client;
    private final IItemService itemService;

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = RabbitConstant.ITEM_SAVE_QUEUE, durable = "true"),
            exchange = @Exchange(name = RabbitConstant.ITEM_EXCHANGE),
            key = RabbitConstant.ITEM_SAVE_ROUTING_KEY
    ))
    public void itemSyncEs(Long itemId) throws IOException {
        log.info("监听到商品上架消息，准备同步 ES，ID: {}", itemId);

        // 查数据
        Item item = itemService.getById(itemId);
        if (item == null || item.getStatus() != 1) {
            return;
        }

        ItemDoc itemDoc = BeanUtil.copyProperties(item, ItemDoc.class);
        try {
            // 写入es
            IndexRequest request = new IndexRequest("item").id(itemDoc.getId().toString());
            request.source(JSONUtil.toJsonStr(itemDoc), XContentType.JSON);
            // 发送请求
            client.index(request, RequestOptions.DEFAULT);
            log.info("ES 同步成功，商品ID: {}", itemId);
        } catch (IOException e) {
            log.error("ES 同步失败，商品ID: {}", itemId, e);
        }

    }
}
