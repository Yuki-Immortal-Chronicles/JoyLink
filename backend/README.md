# JoyLink 后端

这是 JoyLink 的 Spring Boot 后端。目前已经加入 MyBatis 与 MySQL 驱动，并通过环境变量读取本地数据库连接；已实现第一个只读游戏目录查询切片，业务服务的其余部分仍在后续提交中。

## 环境

- JDK 17
- 项目自带 Maven Wrapper，无需全局安装 Maven
- Spring Boot 3.5.16
- MyBatis Spring Boot Starter 3.0.5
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

在 PowerShell 中运行真实连接测试：

```powershell
.\scripts\test-database-connection.ps1
```

脚本固定连接本机 `joylink` 和 `joylink_app`，避免继承意外的远程连接地址。它会在本地提示输入应用密码，在测试期间临时放入当前 PowerShell 进程环境供 Maven 子进程继承，结束后恢复或移除相关环境变量；密码不会写入项目文件或命令行参数。测试核对实际数据库名、匹配到的 MySQL 账户、16 张表以及 MyBatis 自动配置，不写入业务数据。

目录查询的接口契约见仓库中的 `docs/catalog-api.md`。MyBatis XML 位于 `src/main/resources/mapper/catalog/`，后续新增查询应继续使用参数绑定，不把用户输入拼接进 SQL。

启动开发服务器前，需要在当前终端临时设置 `JOYLINK_DB_PASSWORD`；不要把密码写进 `application.properties`、脚本或 Git：

```powershell
.\mvnw.cmd spring-boot:run
```

默认端口为 `8080`。如需覆盖地址或用户名，可分别设置 `JOYLINK_DB_URL`、`JOYLINK_DB_USERNAME`。当前尚未实现健康检查、登录、租赁车或订单 API；这些将在后续独立提交中实现。
