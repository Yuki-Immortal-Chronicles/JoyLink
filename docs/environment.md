# 开发环境检查

首次检查：2026-09-14；最近更新：2026-09-16。除明确记录的 Node.js 安装外，未修改系统配置、连接数据库或读取密码。

| 工具 | 已核实情况 | 对下一阶段的影响 |
| --- | --- | --- |
| Git | `git --version` 为 `2.49.0.windows.1`；仓库已在本工作区初始化 | 可记录真实开发历史；尚未连接远程仓库 |
| JDK | 当前 PATH 的 `java` / `javac` 为 `24.0.2`；另有 `C:\Program Files\Java\jdk-17`，直接运行均为 `17.0.12` | 后端构建已临时指定 JDK 17，编译目标也固定为 Java 17；尚未改动全局 `JAVA_HOME` |
| Maven | 全局 `mvn` 仍不可用；后端现已自带 Maven Wrapper，当前固定下载 Maven `3.9.16` | 已用 Wrapper 和 JDK 17 完成一次上下文测试，无需全局安装 Maven |
| Node.js / npm | 已通过 Windows 包管理器安装官方 Node.js LTS：`C:\Program Files\nodejs\node.exe` 为 `v24.19.0`，`npm.cmd` 为 `11.17.0`；已完成前端依赖安装和生产构建 | 新终端应能获得更新后的 PATH；当前 Codex 进程仍需直接使用该安装路径，不能误用内置 Node |
| MySQL | `MySQL80` 服务为 `Running`；客户端位于 `C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe`，版本 `8.0.46`；`mysql` 不在 PATH | 已有数据库程序，但尚未验证登录权限、建库能力和连接配置 |

后端测试与前端生产构建已通过，MySQL 登录与建库仍未验证。首次 Maven Central 下载速度异常慢，后端测试期间临时使用 HTTPS 公共镜像补齐相同坐标的依赖；该临时设置没有保留在仓库。npm 官方源在依赖解析阶段长时间停滞，前端依赖改由 HTTPS 镜像下载并由锁文件的完整性校验固定版本；项目没有写入全局 npm 镜像配置。
