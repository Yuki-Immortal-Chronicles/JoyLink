# JoyLink 前端

JoyLink｜Switch 卡带租赁平台的 Vue 3 前端项目。当前只有经过构建验证的基础骨架和占位页，尚未实现路由、接口调用或业务功能。

## 本地运行

本项目已在 Node.js `24.19.0` 与 npm `11.17.0` 下验证。进入 `frontend` 目录后执行：

```powershell
npm install
npm run dev
```

开发服务器启动后，按终端给出的本地地址访问页面。

## 构建检查

```powershell
npm run build
```

构建产物会生成到 `dist`，该目录不会提交到 Git。

## 当前依赖

- Vue 3
- Vite

Vue Router、Element Plus 和 Axios 会在首次实际使用时加入，避免空骨架提前携带未使用依赖。
