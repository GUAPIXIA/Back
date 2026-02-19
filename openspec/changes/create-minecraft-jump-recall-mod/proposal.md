## Why

在 Minecraft 游戏中，玩家经常会从高处跳跃或者意外掉落，想要回到之前的位置需要复杂的操作。这个 mod 提供了便捷的跳跃位置回溯功能，让玩家能够快速回到之前的跳跃起点，提升游戏体验。

## What Changes

- 新增跳跃位置记录功能，自动保存玩家最近几次的跳跃起点
- 新增回溯命令，允许玩家选择并传送到之前保存的跳跃位置
- 新增配置文件，可自定义保存的跳跃位置数量
- 支持 Minecraft 1.21.10 版本

## Capabilities

### New Capabilities
- `jump-position-tracking`: 跟踪并记录玩家的跳跃起点位置
- `jump-recall-command`: 提供命令让玩家回溯到之前的跳跃位置
- `mod-configuration`: 提供 mod 配置功能，自定义保存位置数量等参数

### Modified Capabilities

## Impact

- 新增 Java 代码，实现跳跃位置跟踪和回溯功能
- 使用 Minecraft Forge/Fabric 或其他 mod 加载器
- 依赖 Minecraft 1.21.10 API
- 不影响现有游戏功能，纯新增功能
