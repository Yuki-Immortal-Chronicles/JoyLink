# JoyLink 后端

这是 JoyLink 的 Spring Boot 后端骨架，目前仅包含 Web、参数校验和应用上下文测试，尚未接入数据库或实现业务接口。

## 环境

- JDK 17
- 项目自带 Maven Wrapper，无需全局安装 Maven
- Spring Boot 3.5.16

在本机 PowerShell 中可临时指定 JDK 17 后运行测试：

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd test
```

启动开发服务器：

```powershell
.\mvnw.cmd spring-boot:run
```

默认端口为 `8080`。当前没有健康检查或业务 API；这些将在后续独立提交中实现。
