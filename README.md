# LPC-ItemShow - 聊天格式化与物品展示插件

LPC-ItemShow 集成了 LPC (LuckPerms Chat) 聊天格式化功能和 LiteItemShowX 物品展示功能，解决了物品展示无法嵌入聊天句子的问题。

## 核心功能

### 聊天格式化
- 兼容 LuckPerms，直接读取前缀、后缀、组格式等元数据
- 支持为不同用户组设置独立聊天格式
- 内置变量：`{prefix}`, `{suffix}`, `{name}`, `{displayname}`, `{world}` 等
- 支持 PlaceholderAPI 变量
- 支持 1.16+ RGB 颜色代码（`&#RRGGBB` 格式）

### 物品展示
- 聊天内嵌展示：玩家可在句子任意位置输入 `[item]`，系统自动替换为物品组件
  示例：输入 `看我这把 [item] 强不强！` 显示 `看我这把 [钻石剑] 强不强！`
- 鼠标悬停查看物品详细属性（附魔、Lore、属性修饰符等）
- 支持显示物品数量，可自定义括号和数量颜色
- 物品名称颜色自动适配稀有度或附魔状态

### 配置与管理
- 支持 `/lpcitemshow reload` 热重载配置
- 消息提示风格统一，包含前缀与状态图标

## 命令与权限

| 命令 | 描述 | 权限 |
|------|------|------|
| `/lpcitemshow reload` | 重载配置文件 | `lpcitemshow.admin` |
| `/lpcis reload` | 命令别名 | `lpcitemshow.admin` |
| `/lis reload` | 命令别名 | `lpcitemshow.admin` |

| 权限节点 | 描述 | 默认值 |
|----------|------|--------|
| `lpcitemshow.use` | 允许使用物品展示功能 | true |
| `lpcitemshow.admin` | 管理员权限 | op |
| `lpcitemshow.colorcodes` | 允许使用颜色代码 | op |
| `lpcitemshow.rgbcodes` | 允许使用RGB颜色代码 | op |

## 安装说明

1.  依赖：必须安装 LuckPerms，推荐安装 PlaceholderAPI
2.  版本支持：Minecraft 1.16 - 1.20+ (Paper API)
3.  使用方法：
    - 将插件放入 `plugins` 文件夹并重启服务器
    - 在 LuckPerms 中配置前缀/后缀
    - 手持物品在聊天输入 `[item]` 即可展示

## 构建

使用 Maven 构建：
1. 克隆仓库
2. 运行 `build.bat` (Windows) 或 `mvn clean package`
3. 在 `target` 目录获取生成的 JAR 文件

## 开源协议

GNU General Public License v3.0 (GPL-3.0)

基于以下项目开发：
- [LPC](https://github.com/Wikmor/LPC) (Unlicense)
- [LiteItemShowX](https://github.com/myunco/LiteItemShowX) (GPL-3.0)
