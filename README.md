# TorosamyBungeeTool

BungeeCord 代理端工具插件：随机 MOTD / 服务器图标、踢出转送、进服失败统一提示与玩家连接记录导出。

## 功能特性

- **随机 MOTD**：`config.yml` 的 `motds` 段可配置多套 MOTD，每次服务器列表刷新随机选择一套；文本支持 MiniMessage（渐变、加粗等）与 `&` / `§` 传统颜色代码。
- **服务器图标**：每套 MOTD 可指定 `favicon` 目录下的 64×64 图片作为服务器图标。
- **列表信息覆盖**：可自定义显示版本名、最大人数、在线人数与悬停玩家样本列表。
- **踢出转送（原 BungeeKick 功能）**：玩家被某个子服踢出时自动转送到 `kick.server-name`，可选把踢出原因发给玩家；若玩家正是从目标服务器被踢出，则不再转送，避免无限重连。
- **进服失败统一提示**：拦截发往客户端的断线包，把 BungeeCord 自带的英文失败原因替换为 `join-failure.message`，仅在玩家尚未进入任何子服时生效。
- **连接记录**：在玩家登录阶段记录尝试连接的玩家名与时间，可用 `/name look` 查看、`/name save` 导出到 `logs/<uuid>.log`，插件关闭时也会自动导出。
- **运维指令**：`/connect` 手动把在线玩家送往指定子服，`/tbt status` 查看 MOTD 数量、踢出转送状态与未导出记录数。

## 环境要求

| 项目 | 要求 |
| --- | --- |
| 服务端 | BungeeCord 及其兼容代理端（如 Waterfall），Java 17 及以上 |
| 前置插件 | 无（本插件不依赖任何其他插件） |

## 安装

1. 将本插件的 `.jar` 放入代理端（BungeeCord）的 `plugins/` 目录，**不要**放到子服的 `plugins/`。
2. 重启代理，插件会自动生成 `plugins/TorosamyBungeeTool/config.yml`、`favicon/` 与 `logs/` 目录。
3. 如需自定义服务器图标，把 64×64 的图片放入 `plugins/TorosamyBungeeTool/favicon/`，并在 `motds` 中用 `image: 文件名` 引用。
4. 按需修改 `motds`、`kick`、`join-failure`、`messages` 各段。
5. 执行 `/tbt reload` 使配置生效（`/tbt` 不带参数也会重载）。

## 指令

| 指令 | 说明 | 所需权限 |
| --- | --- | --- |
| `/tbt` | 重载配置（等同于 `/tbt reload`） | `torosamybungeetool.admin` |
| `/tbt reload` | 重载 `config.yml`，重新加载 MOTD、转送与提示文本 | `torosamybungeetool.admin` |
| `/tbt status` | 查看 MOTD 数量、踢出转送状态、未导出的连接记录数 | `torosamybungeetool.admin` |
| `/torosamybungeetool` | `/tbt` 的别名 | `torosamybungeetool.admin` |
| `/connect <子服名> <玩家名>` | 把在线玩家发送到指定子服 | `torosamybungeetool.admin` |
| `/name look` | 列出当前记录到的连接尝试（玩家名与时间戳） | `torosamybungeetool.admin` |
| `/name save` | 把连接记录导出到 `logs` 目录 | `torosamybungeetool.admin` |

## 权限

| 权限节点 | 说明 | 默认 |
| --- | --- | --- |
| `torosamybungeetool.admin` | 使用 `/tbt`、`/connect`、`/name` 全部指令 | 需权限插件授予 |

BungeeCord 没有内置权限系统，需通过 LuckPerms 等支持代理端的权限插件授予；控制台默认拥有该权限。

## 配置文件

运行时生成 `config.yml`，并自动创建 `favicon/`（服务器图标）与 `logs/`（导出的连接记录）目录。

```yaml
motds:
  default:
    image: 1.png
    version: "purpur-26.3"
    max: 2026
    online: 100
    sample:
      - "§c任何问题, 请前往官网联系我们!"
    info-top-line: "  <gradient:#A8E6CF:#DCEDC1>&l第一行 MOTD"
    info-bottom-line: "  <gradient:#7A8F85:#C8D8CF>&m      &r<gradient:#C8D8CF:green>&l第二行 MOTD"

kick:
  enabled: true
  server-name: lobby
  show-kick-message: true
  kick-message: "&6你已被踢出! 原因:&4 "

join-failure:
  enabled: true
  message: "&c加入失败, 请前往官网联系我们!"

messages:
  no-permission: "&b[服务器娘]&c你没有权限执行该指令"
  reload-success: "&b[服务器娘]&a配置已重载: &e%motd_amount% &a个 MOTD, 踢出转送 %kick_status%"
```

### motds

`motds` 下每个子节点是一套 MOTD，键名随意：

| 配置项 | 说明 |
| --- | --- |
| `image` | `favicon/` 目录下的图片文件名，必须是 64×64 像素 |
| `version` | 服务器列表中显示的版本名（纯文本，支持 `&` 颜色代码） |
| `max` / `online` | 覆盖显示的最大人数 / 在线人数，负数表示不覆盖 |
| `sample` | 悬停时显示的玩家样本列表，支持 `&` / `§` 颜色代码 |
| `info-top-line` / `info-bottom-line` | 两行 MOTD 文本，支持 MiniMessage 与 `&` / `§` 颜色代码；都为空时显示 `messages.motd-empty` |

### kick

| 配置项 | 说明 |
| --- | --- |
| `enabled` | 是否启用踢出转送，`false` 时关闭 |
| `server-name` | 玩家被踢出后转送的目标子服名，必须已在代理配置中存在 |
| `show-kick-message` | 是否把踢出原因发给玩家 |
| `kick-message` | 提示前缀，后面拼接被踢原因，支持 `&` 与 `§` |

### join-failure

| 配置项 | 说明 |
| --- | --- |
| `enabled` | 是否启用进服失败统一提示 |
| `message` | 玩家尚未进入任何子服就被断开时显示的提示，支持 `&` 与 `§` |

### messages

所有玩家可见的提示文本（无权限、用法提示、重载 / 状态输出、连接与记录提示、无 MOTD 时的列表文本等），支持 `&` 与 `§` 颜色代码和占位符；缺少的键会回退到插件内置默认文本。

## 常见问题

**Q：服务器列表没有显示自定义 MOTD？**
检查 `motds` 下是否有有效配置，执行 `/tbt status` 查看 MOTD 数量；数量为 0 时控制台会输出警告，列表会显示 `messages.motd-empty` 的文本。

**Q：服务器图标不显示？**
图片必须放在 `plugins/TorosamyBungeeTool/favicon/`，且为 64×64 像素、能被 ImageIO 正常读取；控制台会提示文件不存在、格式不支持或尺寸不符的原因。

**Q：玩家被踢出后没有转送到大厅？**
确认 `kick.enabled` 为 `true`、`kick.server-name` 拼写与代理配置中的子服名一致；目标服务器不存在时控制台会输出警告并跳过转送。

**Q：进服失败时仍显示英文原因？**
该功能需要接管玩家连接的 Netty 通道，若控制台出现「无法接管玩家连接通道」警告，说明当前代理版本不兼容，此功能不可用。

**Q：`/name look` 显示没有记录？**
记录只包含玩家尝试连接代理时产生的条目；执行过 `/name save` 或插件关闭后，已导出的记录会被清空。

**Q：修改配置后要重启吗？**
不需要，执行 `/tbt reload` 即可重新加载 MOTD、转送与提示文本。
