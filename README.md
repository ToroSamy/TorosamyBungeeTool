# TorosamyBungeeTool

BungeeCord / Waterfall 代理端综合工具插件：随机 MOTD 与服务器图标、列表信息覆盖、踢出转送、进服失败统一提示、玩家连接尝试记录导出，以及供 QQ 机器人使用的 WebSocket 桥接透传。

> ⚠️ **重要：`config.yml` 中的 `bridge.token` 默认值只是随机生成的示例，请务必自行重新生成！**
>
> 预置的 `bridge.token` 仅用于演示配置格式，**不要**直接用于正式服务器。请自行生成一个新的随机 token，例如：
>
> ```bash
> openssl rand -hex 32
> ```
>
> 然后把代理端 `bridge.token`、机器人 `minecraftService.token` 以及各子服插件 `bungee.token` 全部改成这个新值，保持一致。

## 功能特性

- **随机 MOTD**：`config.yml` 的 `motds` 段可配置多套 MOTD，每次服务器列表刷新随机选择一套；支持 MiniMessage 与 `&`、`§` 传统颜色代码。
- **服务器图标**：每套 MOTD 可引用 `favicon/` 目录下的 64×64 PNG 图标。
- **列表信息覆盖**：可自定义版本名、最大人数、随机在线人数区间与悬停玩家样本；未配置在线人数区间时自动使用定时 ping 子服得到的在线人数总和（包含子服 ServerPlayer 假人）。
- **踢出转送**：玩家被子服踢出时自动转送到 `kick.server-name`，可选显示被踢原因；若玩家正是从目标服务器被踢出，则不再重复转送。
- **进服失败统一提示**：拦截发往客户端的断线包，将 BungeeCord 自带的英文失败原因替换为 `join-failure.message`，只对尚未进入任何子服的玩家生效。
- **连接尝试记录**：在玩家登录阶段记录尝试连接的玩家名与时间，可用 `/tbt track look` 查看、`/tbt track save` 导出到 `logs/<uuid>.log`，插件关闭时也会自动导出。
- **运维指令**：`/tbt connect` 手动把在线玩家送往指定子服，`/tbt status` 查看 MOTD 数量、踢出转送状态与未导出记录数。
- **QQ 机器人桥接**：
  - 代理端内置 WebSocket 服务端，机器人通过 `Authorization: Bearer <token>` 连接。
  - 代理端只做透传，不构造、不解析事件 JSON，也不绑定具体子服插件。
  - 子服插件通过 WebSocket 长连接发来的原始 JSON 直接转发给机器人；机器人发来的原始 JSON 直接转发给所有已连接的子服插件。
  - 支持最大连接数、单帧消息长度、每秒请求数限制与 WebSocket 心跳。

## 环境要求

| 项目 | 要求 |
| --- | --- |
| 代理端 | BungeeCord 及其兼容代理端（如 Waterfall） |
| Java | Java 17 及以上 |
| 前置插件 | 无 |
| 桥接端口 | 默认 `25566`，机器人需要能访问代理端该端口 |

## 安装

1. 将构建出的 `.jar` 放入代理端的 `plugins/` 目录，**不要**放到子服的 `plugins/`。
2. 重启代理端，插件会生成：
   - `plugins/TorosamyBungeeTool/config.yml`
   - `plugins/TorosamyBungeeTool/favicon/`
   - `plugins/TorosamyBungeeTool/logs/`
3. 如需自定义服务器图标，将 64×64 图片放入 `favicon/`，并在 `motds` 中通过 `image: 文件名` 引用。
4. 按需修改 `motds`、`kick`、`join-failure`、`bridge`、`admin-permission`、`messages`。
5. 子服插件通过各自的 `BridgeClient` 建立 WebSocket 连接（握手头 `X-Bridge-Role: backend`）；在 `TorosamyChat` / `TorosamyEssential` 的 `config.yml` 的 `bungee` 段填写 `host`、`port`、`token`，其中 `host` / `port` 指向本插件 `bridge` 的监听地址。
6. 执行 `/tbt reload` 使配置和 MOTD 生效；`bridge` 的监听地址、端口、启用状态修改后需要重启代理端。

## 指令

插件注册的主指令为 `/torosamybungeetool`，别名为 `/tbt`。

| 指令 | 说明 |
| --- | --- |
| `/tbt` / `/tbt help` | 显示 `messages.help` 中的帮助列表 |
| `/tbt reload` | 重载 `config.yml`，重新加载 MOTD、踢出转送提示与全部消息文本 |
| `/tbt status` | 查看 MOTD 数量、踢出转送状态、未导出的连接记录数 |
| `/tbt connect <子服名> <玩家名>` | 把在线玩家送往指定子服 |
| `/tbt track look` | 查看当前记录的玩家连接尝试（玩家名与时间戳） |
| `/tbt track save` | 把当前连接记录导出到 `logs` 目录 |

所有指令均需要权限节点 `admin-permission`，默认 `torosamybungeetool.admin`。

## 权限

| 权限节点 | 说明 | 默认 |
| --- | --- | --- |
| `torosamybungeetool.admin` | 使用 `/tbt`、`/tbt reload`、`/tbt status`、`/tbt connect`、`/tbt track` | 需权限插件授予 |

BungeeCord 本身没有内置权限系统，需要 LuckPerms 等支持代理端的权限插件授予；控制台默认拥有该权限。

## 配置文件

运行时生成 `config.yml`，并自动创建 `favicon/` 与 `logs/` 目录。

```yaml
motds:
  www:
    image: 1.png
    version: "purpur-26.3"
    max: 2026
    min-online: 90
    max-online: 100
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
  message: "&c加入失败, 请前往官网 https://www.bitlie.net 联系我们!"

online-count:
  include-fake-players: true

bridge:
  enabled: true
  bind: "0.0.0.0"
  port: 25566
  token: "你的机器人共享密钥"
  max-connections: 1
  ping-interval-seconds: 30
  max-message-bytes: 65536
  request-rate-limit: 20

admin-permission: "torosamybungeetool.admin"

messages:
  no-permission: "&b[服务器娘]&c你没有权限执行该指令"
  reload-success: "&b[服务器娘]&a配置已重载: &e%motd_amount% &a个 MOTD, 踢出转送 %kick_status%"
```

### motds

`motds` 下每个子节点是一套 MOTD，键名可自定义：

| 配置项 | 说明 |
| --- | --- |
| `image` | `favicon/` 下的图片文件名，必须为 64×64 且能被 ImageIO 读取 |
| `version` | 服务器列表中显示的版本名，纯文本，支持 `&` 颜色代码 |
| `max` | 服务器列表显示的最大人数 |
| `min-online` / `max-online` | 在线人数显示范围，每次列表刷新在区间内随机取值；`min-online < 0`、`max-online <= 0` 或 `max-online < min-online` 时不使用该区间，改用定时 ping 子服缓存的在线人数总和（每 5 秒刷新） |
| `sample` | 悬停时显示的玩家样本列表，支持 `&` / `§` 颜色代码 |
| `info-top-line` / `info-bottom-line` | 两行 MOTD 文本，支持 MiniMessage 与 `&` / `§` 颜色代码；两行都为空时使用 `messages.motd-empty` |

### kick

| 配置项 | 说明 |
| --- | --- |
| `enabled` | 是否启用踢出转送 |
| `server-name` | 被踢后的目标子服名，必须存在于代理配置中 |
| `show-kick-message` | 是否把被踢原因发给玩家 |
| `kick-message` | 提示前缀，后面拼接被踢原因，支持 `&` 与 `§` |

### join-failure

| 配置项 | 说明 |
| --- | --- |
| `enabled` | 是否启用进服失败统一提示 |
| `message` | 玩家尚未进入任何子服就被断开时显示的提示，支持 `&` 与 `§` |

该功能通过接管玩家连接的 Netty 通道实现；若当前代理版本不兼容，控制台会输出 `无法接管玩家连接通道` 警告，此时仅该功能不可用。

### online-count

| 配置项 | 说明 |
| --- | --- |
| `include-fake-players` | 是否把子服假人计入 `%bungee_total%` 以及 MOTD 未设置随机在线人数时的默认在线人数；设为 `false` 时只统计代理上的真实玩家 |

### bridge

| 配置项 | 说明 |
| --- | --- |
| `enabled` | 是否启动 WebSocket 桥接服务，`false` 时不监听端口 |
| `bind` | WebSocket 监听地址，默认 `0.0.0.0` |
| `port` | WebSocket 端口，默认 `25566`，需要防火墙放行 |
| `token` | 机器人握手使用的 token，格式为 `Authorization: Bearer <token>`；留空时桥接服务不启动。**配置中的默认值只是随机生成的示例，请自行生成新的随机 token 并与机器人、子服插件同步修改** |
| `max-connections` | 最大机器人 WebSocket 连接数，连接数达到上限时会关闭旧连接 |
| `ping-interval-seconds` | WebSocket 心跳间隔（秒），`<= 0` 关闭 |
| `max-message-bytes` | WebSocket 单帧最大字符数 |
| `request-rate-limit` | 每个连接每秒最多处理的机器人消息数，`<= 0` 关闭 |

`bridge` 只负责代理端转发，不会自己生成事件 JSON，也不会解析事件内容。代理端同时接受两类 WebSocket 连接：

- **机器人连接**：握手头为 `Authorization: Bearer <token>`，不带角色头或角色为 `robot`。
- **子服桥接连接**：握手头为 `Authorization: Bearer <token>` + `X-Bridge-Role: backend`，由子服插件各自内置的 `BridgeClient`（如 `TorosamyChat`、`TorosamyEssential`）建立，不依赖玩家连接，服务器没有玩家时也能实时收发。

转发关系：

- 子服桥接连接 -> 代理端 -> 机器人连接
- 机器人连接 -> 代理端 -> 所有子服桥接连接

`bridge` 的 `enabled`、`bind`、`port` 修改后需要重启代理端；`token`、消息限制等配置在重新加载后对新连接生效。

### admin-permission

配置管理员权限节点，默认 `torosamybungeetool.admin`。

### messages

所有玩家可见提示文本和 `messages.log.*` 控制台日志都在这里配置：

- 玩家提示支持 `&` 与 `§` 颜色代码。
- 可用占位符包括 `%motd_amount%`、`%kick_status%`、`%records%`、`%server%`、`%player%`、`%time%` 等，具体见各配置项注释。
- `messages.help` 和 `messages.status` 是字符串列表。
- 缺少的配置项会回退到插件内置默认文本。

## 桥接协议

代理端是纯透传层，不限制业务 JSON 结构，但需要遵守以下约定：

- 后端插件发事件给机器人：

```json
{
  "plugin": "TorosamyChat:serverToGroup",
  "params": {
    "message": "[玩家]Steve: 大家好"
  }
}
```

- 机器人发送请求给后端子服：

```json
{
  "plugin": "TorosamyChat",
  "action": "torosamy:bridge",
  "params": {
    "message": "&a[群聊]Steve: &f大家好",
    "sender": "Steve"
  }
}
```

后端插件通过各自的 `BridgeClient` 发送/接收原始 JSON 字符串，它会用 `X-Bridge-Role: backend` 和 `Authorization: Bearer <bridge.token>` 连接到代理端。收到机器人请求后按 `plugin`、`action` 等字段过滤自己需要处理的消息。

注意：

- 如果机器人握手日志出现 `404`，通常表示代理端拒绝了鉴权；请查看代理端日志是否有 `拒绝未授权桥接连接`，并核对 `bridge.token` 是否完全一致。

## 重载与生效范围

执行 `/tbt reload` 会重新加载：

- `motds` 与 MOTD 图标
- `kick` 提示配置
- `join-failure` 提示配置
- `messages` 玩家提示和控制台日志文本
- `admin-permission`

`bridge` 的监听地址、端口、启用状态和频道变化需要重启代理端；已建立连接和监听器不会因为 `/tbt reload` 自动重建。

玩家连接记录不会因为 `/tbt reload` 清空；执行 `/tbt track save` 后才会清空已导出的记录。

## 构建

要求 JDK 17：

```bash
mvn clean package
```

产物位于 `target/TorosamyBungeeTool-<version>.jar`。插件使用 BungeeCord API（`provided`），并将 Java-WebSocket / SLF4J 重定位打包进插件。

## 常见问题

**Q：服务器列表没有显示自定义 MOTD？**
检查 `motds` 是否有有效配置，执行 `/tbt status` 查看 MOTD 数量；数量为 0 时控制台会输出警告，列表显示 `messages.motd-empty`。

**Q：服务器图标不显示？**
图片必须在 `plugins/TorosamyBungeeTool/favicon/`，且是 64×64 像素、可被 ImageIO 正常读取；控制台会输出文件不存在、格式不支持或尺寸不符的原因。

**Q：玩家被踢出后没有转送到大厅？**
确认 `kick.enabled` 为 `true`、`kick.server-name` 与代理配置中的子服名一致；目标服务器不存在时控制台会警告并跳过转送。

**Q：进服失败时仍显示英文原因？**
该功能需要接管玩家连接的 Netty 通道；如果控制台出现 `无法接管玩家连接通道` 警告，说明当前代理版本不兼容。

**Q：`/tbt track look` 显示没有记录？**
记录来自玩家连接代理时的 PreLogin 阶段；执行 `/tbt track save` 或插件关闭后，已导出的记录会被清空。

**Q：机器人连接报 `404` / 握手失败？**
通常是 `bridge.token` 不一致。检查代理端 `plugins/TorosamyBungeeTool/config.yml` 的 `bridge.token` 和机器人连接配置是否一致，修改后重启代理或重新加载配置，同时确认端口和防火墙已放行。

**Q：机器人收到 MC 消息但 QQ 没显示？**
确认子服插件的 `BridgeClient` 已连接到代理端（代理端日志有 `子服桥接已连接`），并检查子服插件 `bungee.host` / `bungee.port` / `bungee.token` 与代理端 `bridge` 配置是否一致。

**Q：修改配置后要重启吗？**
普通配置执行 `/tbt reload` 即可；`bridge` 的绑定地址、端口、启用状态修改后需要重启代理端。