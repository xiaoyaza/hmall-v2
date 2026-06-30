package com.hmall.api.client;
import com.hmall.api.dto.ItemDTO;
import com.hmall.api.dto.OrderDetailDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collection;
import java.util.List;

//声明服务名称
@FeignClient("item-service")
public interface ItemClient {

    //声明请求方式
    @GetMapping("/items")  //声明请求路径
    // 返回值类型
    List<ItemDTO> queryItemByIds(@RequestParam("ids") Collection<Long> ids);   //声明请求参数

    /**
     *
     * @param items
     */
    @PutMapping("/items/stock/deduct")
    void deductStock(@RequestBody Collection<OrderDetailDTO> items);
}
