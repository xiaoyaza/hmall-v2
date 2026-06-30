package com.hmall.cart;

import com.hmall.api.client.ItemClient;
import com.hmall.api.config.DefaultFeignConfig;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.context.annotation.ApplicationScope;

//- 全局生效：在@EnableFeignClients中配置，针对所有FeignClient生效。
//@EnableFeignClients(defaultConfiguration = DefaultFeignConfig.class)
//- 局部生效：在某个FeignClient中配置，只对当前FeignClient生效
//@FeignClient(value = "item-service", configuration = DefaultFeignConfig.class)
// 启动OpenFeign功能
@EnableFeignClients(basePackages = "com.hmall.api.client" , defaultConfiguration = DefaultFeignConfig.class)
//@EnableFeignClients(clients = {ItemClient.class})
@MapperScan(basePackages = "com.hmall.cart.mapper")
@SpringBootApplication
public class CartApplication {
    public static void main(String[] args) {
        SpringApplication.run(CartApplication.class, args);
    }
}
