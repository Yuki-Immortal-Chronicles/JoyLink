# JoyLink 后端

这是 JoyLink 的 Spring Boot 后端。目前已经加入 MyBatis、MySQL 驱动和 BCrypt 加密，并通过环境变量读取本地数据库连接；已实现游戏目录查询、顾客账户认证、收货地址、租赁车、待支付订单和本地模拟支付后端切片，发货、归还、邮件和管理员接口仍在后续提交中。

## 环境

- JDK 17
- 项目自带 Maven Wrapper，无需全局安装 Maven
- Spring Boot 3.5.16
- MyBatis Spring Boot Starter 3.0.5
- Spring Security Crypto（仅用于 BCrypt 密码哈希，不启用默认安全链）
- MySQL 8；后端使用权限受限的 `joylink_app@localhost`，不使用 `root`

在本机 PowerShell 中可临时指定 JDK 17 后运行测试：

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd test
```

普通测试不读取真实数据库密码。数据库连接测试在没有 `JOYLINK_DB_PASSWORD` 时会明确跳过，不会把“跳过”记作连接成功。

## 数据库连接

默认连接参数如下：

- 地址：`jdbc:mysql://localhost:3306/joylink`
- 用户名：`joylink_app`
- 密码：项目默认配置仅引用当前进程的 `JOYLINK_DB_PASSWORD` 环境变量，不设置默认值

本地开发可以在 `backend/application-local.properties` 中设置 `spring.datasource.password`。该文件已被 Git 忽略；用 `local` profile 运行时由 Spring Boot 读取。环境变量配置仍可使用。

## 标准启动

本项目当前中文目录曾导致 Maven 派生 Java 进程的 classpath 乱码。应先将完整项目（包含 Git 历史）移动到纯英文路径，再在 `backend` 目录运行：

```powershell
.\mvnw.cmd "-Dspring-boot.run.profiles=local" spring-boot:run
```

此次修复没有移动工作目录。已有的 `scripts` 是历史辅助工具，不作为推荐启动或每日检查流程。默认端口为 8080；已有演示数据 SQL 位于 `database/fixtures/catalog-demo.sql`，不会随启动自动导入。

## 业务数据库测试

`BusinessDatabaseIntegrationTests` 使用真实 Spring 事务和 MySQL；普通单元测试不能替代它。先在独立测试实例上创建专用空库 `joylink_review_test`，不要使用业务数据库。该测试会建表并清理测试表数据，测试账户需要建表和创建触发器权限。配置：

```powershell
$env:JOYLINK_TEST_DB_URL = 'jdbc:mysql://127.0.0.1:13317/joylink_review_test'
$env:JOYLINK_TEST_DB_USERNAME = '测试实例账户'
# 有密码的测试实例还需设置 JOYLINK_TEST_DB_PASSWORD。
.\mvnw.cmd "-Dtest=BusinessDatabaseIntegrationTests" test
```

仅当 URL 明确以 `/joylink_review_test` 结尾时运行；未配置时会跳过，不能记为通过。测试包括失败支付恢复、扣库存后异常回滚、订单归属、禁用账户、分页，以及两类各重复 10 次的并发支付。2026-10-12 使用临时 MySQL 8.0.46 实例完成实际验证，未连接原有业务库。

后续新增发货测试：管理员权限与降权/停用、物流与待发送邮件入库、重复提交、分页、事务回滚，以及重复 5 次的同订单并发发货。测试只使用虚构管理员账户，不初始化业务库管理员；邮件仅检查 `PENDING` 记录，没有发送真实邮件。

接口契约见 `docs/catalog-api.md`、`docs/auth-api.md`、`docs/address-api.md`、`docs/cart-api.md`、`docs/order-api.md` 和 `docs/payment-api.md`。会话由 Servlet 容器维护，业务接口通过共同的 CurrentUser 服务重新检查账号有效性。生产环境应通过 HTTPS 并设置 `JOYLINK_SESSION_COOKIE_SECURE=true`。
