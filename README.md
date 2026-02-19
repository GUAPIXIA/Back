# Jump Recall Mod

一个 Minecraft Fabric 模组，用于记录玩家起跳位置，并快速回溯到最近或历史跳跃点。

## 功能简介
- 自动记录玩家每次起跳时的位置
- 支持按键快速回溯最近一次跳跃位置（默认 `R`）
- 支持命令查看并回溯历史跳跃点
- 支持清空个人跳跃历史
- 支持跨维度回溯（主世界/下界/末地）
- 支持持久化存储与历史数量上限配置

## 按键绑定
- 默认按键：`R`
- 按键动作：执行回溯到默认位置（等价于 `/jump-recall default`）
- 可在游戏内 `选项 -> 控制` 中修改按键

## 命令
| 命令 | 说明 |
|---|---|
| `/jump-recall` | 列出当前玩家的跳跃历史 |
| `/jump-recall list` | 同上 |
| `/jump-recall last` | 回溯到最近一次跳跃位置 |
| `/jump-recall default` | 回溯到默认位置 |
| `/jump-recall default <index>` | 设置默认回溯位置（范围 1~maxHistorySize） |
| `/jump-recall tip` | 查看文本提示信息开关状态 |
| `/jump-recall tip <true/false>` | 开启/关闭文本提示信息 |
| `/jump-recall <index>` | 回溯到指定索引的跳跃位置 |
| `/jump-recall clear` | 清空当前玩家跳跃历史 |

## 配置
配置文件路径：`config/jump-recall-mod.json`

```json
{
  "maxHistorySize": 10,
  "defaultRecallOffset": 2,
  "tipMessagesEnabled": true,
  "persistentStorageEnabled": true,
  "requireOperatorPermissions": false
}
```

- `maxHistorySize`: 每位玩家最多保留的历史记录数量
- `defaultRecallOffset`: 默认回溯到倒数第 N 次记录（1=最近一次）
- `tipMessagesEnabled`: 是否显示聊天栏文本提示信息
- `persistentStorageEnabled`: 是否在重启后保留历史数据
- `requireOperatorPermissions`: 是否仅允许管理员使用命令

## 构建
```bash
./gradlew build
```

## 许可证
MIT
