# 本地目录联调 fixture

`catalog-demo.sql` 只用于本地开发验证，不会被 Spring Boot 自动执行，也不会删除非 fixture 数据。它包含：

- 两个启用分类；
- `zh-CN` 和 `en-US` 两种启用语言；
- 两个在架游戏（一个有库存、一个无库存）；
- 一个下架游戏，用于验证公开目录可见性；
- 对应的库存和语言关系。

在 `backend` 目录运行下面的脚本即可加载。脚本会把 SQL 临时复制到 ASCII 路径，以避开 Windows 中文路径的 MySQL 客户端兼容问题；临时文件在结束后删除。

```powershell
.\scripts\load-catalog-fixture.ps1
```

脚本使用 `joylink_app` 进行 CRUD 写入，密码只在 MySQL 客户端的交互提示中输入，不写入项目文件、命令行参数或 Git。重复运行不会重置已存在的 fixture 库存。
