# HMall V2 Vibe Coding Rules

这份规则用于本项目的 AI 协作、快速改 bug、联调和小步开发。修改代码前先读相关上下文，避免凭感觉跨模块乱改。

## 项目画像

- 技术栈：Java 17、Spring Boot 3.2.4、Spring Cloud 2023.0.0、Spring Cloud Alibaba 2023.0.3.3、MyBatis-Plus 3.5.12、Nacos、OpenFeign。
- 根模块：`hm-common`、`hm-api`、`services`、`gateway`。
- 业务服务：
  - `services/item-service`：商品、搜索、库存。
  - `services/cart-service`：购物车。
  - `services/user-service`：登录、用户、地址、余额扣减。
  - `services/trade-service`：订单。
  - `services/pay-service`：支付单、余额支付。
- 公共模块：
  - `hm-common`：通用异常、分页、Bean 拷贝、MVC 拦截器、`UserContext`。
  - `hm-api`：Feign Client 和跨服务 DTO。
  - `gateway`：统一鉴权，解析 token 后向下游传 `user-info` 请求头。

## 修改前必须先读

- 改 Controller 前，先读对应 Service、DTO/PO、Mapper，以及前端或 nginx 实际请求路径。
- 改 Service 前，先读调用方、被调用的 Feign Client、数据库实体和事务边界。
- 改公共模块 `hm-common` 或 `hm-api` 前，先确认所有依赖服务是否需要重新编译和重启。
- 改网关或 nginx 代理前，先确认真实服务端口、前端 `axios.defaults.baseURL`、请求路径和当前运行进程。
- 遇到“重启了还是不生效”，先查运行进程是否加载了新 class，不要只看源码。

## 编码风格

- 优先沿用现有分层：`controller -> service -> mapper`，实体放 `domain/po`，请求 DTO 放 `domain/dto`，响应 VO 放 `domain/vo`，查询条件放 `domain/query`。
- Service 实现类继承 `ServiceImpl<Mapper, Entity>`，简单查询优先用 MyBatis-Plus `lambdaQuery()` / `lambdaUpdate()`。
- 构造注入优先用 Lombok `@RequiredArgsConstructor` 和 `private final`。
- 跨服务调用统一放 `hm-api` 的 Feign Client，不要在业务服务里手写 URL。
- 公共返回分页使用 `PageDTO.of(...)`，分页参数使用 `PageQuery` 或继承它的 Query 对象。
- 参数校验和业务异常优先用现有异常：`BadRequestException`、`BizIllegalException`、`ForbiddenException`、`UnauthorizedException`。
- 不做无关重构，不批量改乱码注释，不顺手格式化整个项目。

## 鉴权与用户上下文

- 网关负责解析 `authorization` token，并把用户 id 写入下游请求头 `user-info`。
- 下游服务通过 `hm-common` 的 `UserInfoInterceptor` 读取 `user-info`，调用 `UserContext.setUser(Long)` 存入 ThreadLocal。
- 业务代码读取当前用户必须用 `UserContext.getUser()`，不要从 Controller 额外传用户 id。
- ThreadLocal 必须在请求结束后清理，推荐在拦截器 `afterCompletion` 调用 `UserContext.removeUser()`。
- 判断请求头是否存在时使用“非空再转换”：`ObjectUtil.isNotEmpty(userId)` 后再 `Long.valueOf(userId)`。

## Feign 规则

- Feign Client 路径必须和服务端 Controller 完全一致，尤其注意 `{}` 闭合：
  - 正确：`@PutMapping("/{orderId}")`
  - 错误：`@PutMapping("/{orderId")`
- `@PathVariable` 必须显式写名称，例如 `@PathVariable("orderId") Long orderId`。
- Feign 改动在 `hm-api`，依赖它的服务必须重新编译并重启，否则运行中的 JVM 仍使用旧注解。
- Feign 报错里出现 `%7Bxxx`，通常说明路径模板没有被正确解析，优先检查注解路径。

## 搜索与商品分页

- 门户搜索页请求 `/api/search/list`，nginx 需要转发到 `item-service` 的 `/search/list`。
- 后台商品管理请求 `/api/items/page`，默认每页 5 条可能是前端 `pageSize` 设置，不代表数据库只有 5 条。
- 搜索条件要用 `ItemPageQuery`，常见字段：`id`、`key`、`category`、`brand`、`minPrice`、`maxPrice`。
- 门户搜索通常只查上架商品：`status = 1`；后台管理是否过滤状态要按页面需求决定。
- 如果页面永远显示 5 条固定商品，先看浏览器请求是否 404/500；前端可能进入 catch 后显示测试数据。

## 支付与订单链路

- 下单链路：`trade-service` 创建订单 -> 查商品 -> 保存订单详情 -> 清购物车 -> 扣库存。
- 支付链路：`pay-service` 创建支付单 -> 扣用户余额 -> 更新支付单 -> Feign 通知 `trade-service` 标记订单已支付。
- `pay-service` 通知订单成功时，应传业务订单号或支付单绑定的订单号，确认字段语义后再改。
- 支付、下单、扣库存这类流程要注意事务边界，不要吞异常导致部分成功。

## nginx 与前端联调

- 前端 nginx 配置通常在 `D:\java\springcloud\hmall-nginx\conf\nginx.conf`，不在本仓库内。
- 修改 nginx 配置后必须 reload 或重启 nginx；如果多组 nginx 进程存在，要先确认监听 18080/18081/18082 的 PID。
- Windows 下保存 nginx 配置要用 UTF-8 无 BOM，否则 nginx 可能报 `unknown directive`。
- 修改代理后至少用接口直连和 nginx 代理各测一次：
  - 直连：`http://localhost:8083/search/list?...`
  - 代理：`http://localhost:18080/api/search/list?...`

## 数据库与配置

- 各服务数据库配置在 `application.yml`，本地敏感配置在 `application-local.yaml`。
- 不要把真实密码、token、jks 私钥等提交到仓库。
- BCrypt 密码必须是标准格式，例如 `$2a$10$...` 或 `$2b$10$...`，不能拼错前缀。
- MyBatis-Plus 默认字段驼峰映射已开启，实体字段和数据库列不一致时使用 `@TableField`。

## 验证命令

- 改公共模块或多个服务后，优先编译受影响模块：
  - `mvn -q -pl hm-common,hm-api,services/item-service,services/cart-service,services/trade-service,services/pay-service,services/user-service -am compile`
- 只改某个服务时：
  - `mvn -q -pl services/item-service -am compile`
  - `mvn -q -pl services/pay-service -am compile`
- 如果编译通过但运行没变化，重启对应服务。Spring Boot 进程不会自动加载已经改好的 class。

## 工作区卫生

- 不要把 `logs/`、`target/`、IDE 生成文件当成业务改动处理。
- 看到已有未提交改动时，先判断是否和当前任务相关；不要回滚用户改动。
- 修改外部目录，例如 nginx 配置，必须明确说明并验证生效。
- 最终说明要包含：改了哪些文件、验证了什么、哪些服务需要重启。
