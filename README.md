# 💎 LPC-ItemShow —— 聊天格式化与物品展示二合一插件

**LPC-ItemShow** 将轻量级聊天格式化插件 **LPC** (LuckPerms Chat) 与物品展示插件 **LiteItemShowX** 完美融合，不仅继承了双方的优点，还解决了物品展示无法嵌入聊天句子的痛点。

### ✨ 核心功能

#### 1. 💬 强大的聊天格式化 (LPC 核心)
*   **完美兼容 LuckPerms**：直接读取 LuckPerms 的元数据（Meta），包括前缀、后缀、组格式等。
*   **高度自定义**：支持针对不同用户组设置不同的聊天格式（如管理员显示为红色，普通玩家显示为绿色）。
*   **变量支持**：内置丰富变量，支持 `{prefix}`, `{suffix}`, `{name}`, `{displayname}`, `{world}` 等。
*   **PAPI 支持**：全面支持 PlaceholderAPI 变量。
*   **RGB 色彩**：支持 1.16+ 的 RGB 颜色代码（`&#RRGGBB` 格式）。

#### 2. ⚔️ 智能物品展示 (Item Show)
*   **聊天内嵌展示**：玩家可以在句子的**任何位置**输入 `[item]`（关键词可配置），系统会自动将其替换为物品组件。
    *   *示例：* 输入 `看我这把 [item] 强不强！` ➔ 显示 `看我这把 [钻石剑] 强不强！`
*   **鼠标悬停**：鼠标悬停在物品名称上，即可查看详细属性（附魔、Lore、属性修饰符等）。
*   **智能排版**：支持显示物品数量（如 `[钻石 x64]`），并在配置中自定义括号和数量的颜色。
*   **颜色自适应**：物品名称颜色会自动适配稀有度或附魔状态（如附魔物品显示青色，神器显示粉色）。

#### 3. 🛠️ 简单易用的配置
*   **全中文注释**：配置文件（config.yml）。
*   **热重载**：支持 `/lpcitemshow reload` 命令应用配置更改，无需重启服务器。

### 📋 命令与权限

| 命令 | 描述 | 权限 |
| :--- | :--- | :--- |
| `/lpcitemshow reload` | 重载配置文件 | `lpcitemshow.admin` |

| 权限节点 | 描述 | 默认拥有 |
| :--- | :--- | :--- |
| `lpcitemshow.use` | 允许在聊天中使用 `[item]` 展示物品 | 所有人 (True) |
| `lpcitemshow.admin` | 允许使用管理命令 | OP |
| `lpcitemshow.colorcodes` | 允许在聊天中使用 `&` 颜色代码 | OP |
| `lpcitemshow.rgbcodes` | 允许在聊天中使用 RGB 颜色代码 | OP |

### 🔧 安装说明

1.  **依赖**：必须安装 **LuckPerms**。推荐安装 **PlaceholderAPI** 以获得完整体验。
2.  **版本**：支持 Minecraft 1.16 - 1.21+ (基于 Paper API 构建)。
3.  **使用**：
    *   将插件放入 `plugins` 文件夹并重启服务器。
    *   在 LuckPerms 中设置好前缀/后缀。
    *   在聊天框手持物品输入 `[item]` 即可展示。

### 🏗️ 构建

本项目使用 Maven 进行构建。

1. 克隆仓库
2. 运行 `mvn clean package`
3. 在 `target` 目录找到生成的 JAR 文件

### 📄 开源协议

GNU General Public License v3.0 (GPL-3.0)

本项目基于以下开源项目进行合并与二次开发：
*   [LPC](https://github.com/Wikmor/LPC) (Unlicense)
*   [LiteItemShowX](https://github.com/myunco/LiteItemShowX) (GPL-3.0)

根据 GPL 协议的传染性原则，本项目必须继承 **GPL-3.0** 协议。这意味着您可以自由地查看、修改和分发源代码，但**所有衍生作品也必须在 GPL-3.0 下开源**。
