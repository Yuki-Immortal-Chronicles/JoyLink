# JoyLink 前端

JoyLink｜Switch 卡带租赁平台的 Vue 3 前端项目。当前包含一个只读游戏目录切片：页面通过 `GET /api/catalog/games` 查询公开目录，可按名称和基础条件筛选，并提供分页与详情入口；不写入数据库，也不填充演示数据。

## 本地运行

本项目已在 Node.js `24.19.0` 与 npm `11.17.0` 下验证。进入 `frontend` 目录后执行：

```powershell
npm install
npm run dev
```

开发服务器启动后，按终端给出的本地地址访问页面。

开发服务器默认把 `/api` 转发到 `http://localhost:8080`。如后端运行在其他地址，可在启动前设置 `VITE_BACKEND_URL`；部署时可用 `VITE_API_BASE_URL` 指定完整 API 前缀。

## 构建检查

```powershell
npm run build
```

构建产物会生成到 `dist`，该目录不会提交到 Git。

## 当前依赖

- Vue 3
- Vite

当前只使用浏览器原生 `fetch`，暂不引入 Vue Router、Element Plus 或 Axios。
