package com.idle.item.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.idle.api.dto.ItemDTO;
import com.idle.api.dto.OrderDetailDTO;
import com.idle.common.domain.PageDTO;
import com.idle.common.domain.PageQuery;
import com.idle.common.domain.R;
import com.idle.common.utils.BeanUtils;
import com.idle.common.utils.UserContext;
import com.idle.item.domain.po.Item;
import com.idle.item.service.IItemService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "商品管理相关接口")
@RestController
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemController {

    private final IItemService itemService;

    @ApiOperation("分页查询商品")
    @GetMapping("/page")
    public R<PageDTO<ItemDTO>> queryItemByPage(PageQuery query) {
        // 1.分页查询
        Page<Item> result = itemService.page(query.toMpPage("update_time", false));
        // 2.封装并返回
        return R.ok(PageDTO.of(result, ItemDTO.class));
    }

    @ApiOperation("根据id批量查询商品")
    @GetMapping
    public R<List<ItemDTO>> queryItemByIds(@RequestParam("ids") List<Long> ids) throws InterruptedException {
        return R.ok(itemService.queryItemByIds(ids));
    }

    @ApiOperation("根据id查询商品")
    @GetMapping("{id}")
    public R<ItemDTO> queryItemById(@PathVariable("id") Long id) {
        return R.ok(BeanUtils.copyBean(itemService.getById(id), ItemDTO.class));
    }

    /**
     * C2C 发布闲置商品接口
     * 请求方式：POST /items
     */
    @ApiOperation("发布闲置")
    @PostMapping
    public R saveItem(@RequestBody ItemDTO itemDTO) {
        // 获取用户id
        Long userId = UserContext.getUser();
        // 新增
        itemService.publishItem(userId,itemDTO);
        return R.ok();
    }

    @ApiOperation("更新商品状态")
    @PutMapping("/status/{id}/{status}")
    public R updateItemStatus(@PathVariable("id") Long id, @PathVariable("status") Integer status){
        Item item = new Item();
        item.setId(id);
        item.setStatus(status);
        itemService.updateById(item);
        return R.ok();
    }

    @ApiOperation("更新商品")
    @PutMapping
    public R updateItem(@RequestBody ItemDTO item) {
        // 不允许修改商品状态，所以强制设置为null，更新时，就会忽略该字段
        item.setStatus(null);
        // 更新
        itemService.updateById(BeanUtils.copyBean(item, Item.class));
        return R.ok();
    }

    @ApiOperation("获取我发布的商品")
    @GetMapping("my")
    public R<List<ItemDTO>> getMy(){
        Long userId = UserContext.getUser();
        return R.ok(itemService.getMy(userId));
    }

    @ApiOperation("根据id删除商品")
    @DeleteMapping("{id}")
    public R deleteItemById(@PathVariable("id") Long id) {
        itemService.removeById(id);
        return R.ok();
    }

    @ApiOperation("批量扣减库存")
    @PutMapping("/stock/deduct")
    public void deductStock(@RequestBody List<OrderDetailDTO> items){
        itemService.deductStock(items);
    }


    @ApiOperation("锁定商品(下单)")
    @PutMapping("/lock/{id}")
    public void lockItem(@PathVariable("id") Long id) {
        itemService.lockItem(id);
    }

    @ApiOperation("解锁商品(取消订单)")
    @PutMapping("/unlock/{id}")
    public void unlockItem(@PathVariable("id") Long id) {
        itemService.unlockItem(id);
    }


}
