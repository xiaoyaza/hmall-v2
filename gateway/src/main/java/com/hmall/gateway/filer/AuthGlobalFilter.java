package com.hmall.gateway.filer;
import cn.hutool.core.text.AntPathMatcher;
import com.hmall.gateway.config.AuthProperties;
import com.hmall.gateway.util.JwtTool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

@EnableConfigurationProperties(AuthProperties.class)
@Component
public class AuthGlobalFilter implements GlobalFilter {

    @Autowired
    private AuthProperties authProperties;

    // 字符串匹配工具类
    private AntPathMatcher antPathMatcher = new AntPathMatcher();
    @Autowired
    private JwtTool jwtTool;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 获取Request 和Response 对象
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();

        //2、获取请求路径，并判断路径是否需要拦截【登录路径/几ogin、商品查询/items】
        String url = request.getURI().getPath().toString();

        // 2.1 获取所有不需要校验登录的路径
        // 2.2  逐个和当前路径进行匹配，如果匹配就放行
        boolean result = authProperties.getExcludePaths().stream().anyMatch(pattern -> antPathMatcher.match(pattern, url));
        if (result){
            return chain.filter(exchange);
        }

        //3、需要拦截：获取用户token令牌
        String token = request.getHeaders().getFirst("authorization");

        //4、校验令牌->校验失败->拦截
        Long userId = null;
        try {
            userId = jwtTool.parseToken(token);
        } catch (Exception e) {
            // 显示参数错误
            //拦截
            response.setStatusCode(HttpStatus.UNAUTHORIZED); //响应状态码
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON); //响应JSON类型
            return response.writeWith(Mono.just(response.bufferFactory().wrap("{\"msg\":\"请先登录\"}".getBytes(StandardCharsets.UTF_8))));
        }

        //5、令牌校验成功->解析令牌->获取令牌中用户信息->封装请求头->服务转发的时候，，一起传递给下游服务
        // 获取用户ID
        String userIdString = userId.toString();
        ServerHttpRequest newRequest = request.mutate()
                .headers(httpHeaders -> httpHeaders.set("user-info", userIdString))
                .build();
        ServerWebExchange newExchange = exchange.mutate()
                .request(newRequest)
                .build();

        //6、放行
        return chain.filter(newExchange);
    }
}
