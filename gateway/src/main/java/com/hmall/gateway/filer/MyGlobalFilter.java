package com.hmall.gateway.filer;


import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

public class MyGlobalFilter implements GlobalFilter {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // request： 客户端请求封装的对象
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();

        // 获取前端提交的参数
        String city = request.getQueryParams().getFirst("city");

        // 获取请求头信息
        String host = request.getHeaders().getFirst("Host");

        // 封装头信息 ->  转发给微服务 -> 微服务可以获取头信息
        request.mutate().header("userId","123456789");

        if(city.equals("usa")){
            //拦截
            response.setStatusCode(HttpStatus.UNAUTHORIZED); //响应状态码
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON); //响应JSON类型
            return response.writeWith(Mono.just(response.bufferFactory().wrap("{\"msg\":\"不支持美国人访问!\"}".getBytes(StandardCharsets.UTF_8))));
        }

        //当前过滤器执行完成，放行执行下一个过滤器
        return chain.filter(exchange);
    }
}
