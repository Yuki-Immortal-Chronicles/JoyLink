# JoyLink 后端

这是 JoyLink 的 Spring Boot 后端。目前使用 MyBatis、MySQL、BCrypt 和 Spring Boot Mail；已实现目录、顾客认证、地址、租赁车、订单、模拟支付、管理员发货、发货邮件和顾客确认收货。归还和其余管理功能仍待完成。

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

## 发货邮件配置

在被 Git 忽略的 `backend/application-local.properties` 中配置，并按上面的标准方式启用 `local` profile。以下仅为占位示例，实际主机、端口和认证方式以邮箱服务商说明为准：

```properties
spring.mail.host=你的SMTP主机
spring.mail.port=587
spring.mail.username=你的发件邮箱
spring.mail.password=你的本地授权码
joylink.mail.from=你的发件邮箱
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
```

不要提交本地配置或在聊天中发送授权码。默认连接、读、写超时分别为 5 秒（不是整个请求限时 5 秒）。未配置发送器或有效发件地址时不尝试发送，状态保持原值、尝试次数不增加；配置存在不等于认证或网络可用。

管理页面在发货成功后单独请求发送邮件，发送失败不回滚发货。详情显示发送状态，并提供手动发送/重试；没有定时自动重试。调用发货 API 本身只生成待发送记录。`SENT` 表示 SMTP 服务器接收，不保证收件箱到达或已读。SMTP 和数据库无法原子提交，超时或发送后进程异常时结果可能不确定，重试前应核对收件箱，不能承诺绝对只投递一次。

邮件测试使用仅监听本机、不转发邮件的 SMTP 接收器，验证中文正文、拒收和重试；独立 MySQL 测试另验证状态持久化及并发发送。尚未使用外部邮箱验证实际收件。

## 业务数据库测试

`BusinessDatabaseIntegrationTests` 使用真实 Spring 事务和 MySQL；普通单元测试不能替代它。先在独立测试实例上创建专用空库 `joylink_review_test`，不要使用业务数据库。该测试会建表并清理测试表数据，测试账户需要建表和创建触发器权限。配置：

```powershell
$env:JOYLINK_TEST_DB_URL = 'jdbc:mysql://127.0.0.1:13317/joylink_review_test'
$env:JOYLINK_TEST_DB_USERNAME = '测试实例账户'
# 有密码的测试实例还需设置 JOYLINK_TEST_DB_PASSWORD。
.\mvnw.cmd "-Dtest=BusinessDatabaseIntegrationTests" test
```

仅当 URL 明确以 `/joylink_review_test` 结尾时运行；未配置时会跳过，不能记为通过。测试包括失败支付恢复、扣库存后异常回滚、订单归属、禁用账户、分页，以及两类各重复 10 次的并发支付。2026-10-12 使用临时 MySQL 8.0.46 实例完成实际验证，未连接原有业务库。

后续新增发货测试：管理员权限与降权/停用、物流与待发送邮件入库、重复提交、分页、事务回滚，以及重复 5 次的同订单并发发货。测试只使用虚构管理员账户，不初始化业务库管理员；发货事务检查 `PENDING` 记录，邮件专项测试通过本机 SMTP 接收器验证拒收重试和并发请求只形成一次成功尝试，不向外部发信。

接口契约见 `docs/catalog-api.md`、`docs/auth-api.md`、`docs/address-api.md`、`docs/cart-api.md`、`docs/order-api.md` 和 `docs/payment-api.md`。会话由 Servlet 容器维护，业务接口通过共同的 CurrentUser 服务重新检查账号有效性。生产环境应通过 HTTPS 并设置 `JOYLINK_SESSION_COOKIE_SECURE=true`。
