# 开发环境检查

首次检查：2026-09-14；最近更新：2026-09-18。除明确记录的 Node.js 安装和本地 `joylink` 数据库初始化外，未修改系统配置；数据库密码仅由项目使用者在本地窗口交互输入，Codex 未读取或保存该密码。

| 工具 | 已核实情况 | 对下一阶段的影响 |
| --- | --- | --- |
| Git | `git --version` 为 `2.49.0.windows.1`；仓库已在本工作区初始化 | 可记录真实开发历史；尚未连接远程仓库 |
| JDK | 当前 PATH 的 `java` / `javac` 为 `24.0.2`；另有 `C:\Program Files\Java\jdk-17`，直接运行均为 `17.0.12` | 后端构建已临时指定 JDK 17，编译目标也固定为 Java 17；尚未改动全局 `JAVA_HOME` |
| Maven | 全局 `mvn` 仍不可用；后端现已自带 Maven Wrapper，当前固定下载 Maven `3.9.16` | 已用 Wrapper 和 JDK 17 完成一次上下文测试，无需全局安装 Maven |
| Node.js / npm | 已通过 Windows 包管理器安装官方 Node.js LTS：`C:\Program Files\nodejs\node.exe` 为 `v24.19.0`，`npm.cmd` 为 `11.17.0`；已完成前端依赖安装和生产构建 | 新终端应能获得更新后的 PATH；当前 Codex 进程仍需直接使用该安装路径，不能误用内置 Node |
| MySQL | `MySQL80` 服务为 `Running`；客户端位于 `C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe`，版本 `8.0.46`；已通过本地交互式 `root` 认证创建 `joylink`，并核验 16 张空表 | 本机建库能力已经验证；尚未创建应用专用账户，也未配置后端数据源 |

后端测试、前端生产构建和本机 MySQL 首次建库均已分别验证。数据库现有 `root` 密码没有保存在项目中；当前仍需创建应用专用账户并通过环境变量配置后端连接，之后才能进行业务读写测试。首次 Maven Central 下载速度异常慢，后端测试期间临时使用 HTTPS 公共镜像补齐相同坐标的依赖；该临时设置没有保留在仓库。npm 官方源在依赖解析阶段长时间停滞，前端依赖改由 HTTPS 镜像下载并由锁文件的完整性校验固定版本；项目没有写入全局 npm 镜像配置。
