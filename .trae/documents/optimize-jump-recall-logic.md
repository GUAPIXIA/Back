# 优化跳跃记录逻辑计划

## 问题分析

当前实现存在的问题：
1. **跳跃记录位置不准确**：在 `recordJump` 方法中直接记录 `player.getY()`，这是玩家跳跃时的位置，可能是空中的位置
2. **传送位置不安全**：传送时直接使用记录的坐标，没有验证目标位置是否有地面支撑，可能导致玩家传送到空中后掉落

## 优化目标

- 记录跳跃时玩家脚下的地面方块位置，而不是空中的位置
- 传送时确保目标位置在方块之上，避免传送到空气方块上

## 实现步骤

### 步骤 1：修改 JumpPosition 数据类
- 添加一个可选的 `safeY` 字段，存储安全的高度值
- 或者直接在构造时计算安全的 Y 坐标

### 步骤 2：在 JumpHistoryManager 中添加地面检测逻辑
- 创建 `findSafeGroundY` 方法，用于查找安全的地面 Y 坐标
- 使用 `BlockView.rayCast` 或向下遍历方块找到最近的固体方块
- 考虑使用 Minecraft 的 `BlockPos` 和 `BlockState` API

### 步骤 3：修改 recordJump 方法
- 在记录跳跃位置时，调用地面检测方法
- 记录玩家脚下的地面位置，而不是空中的位置
- 确保记录的 Y 坐标是地面方块上方的高度

### 步骤 4：修改 teleportPlayer 方法（可选的安全检查）
- 在传送前验证目标位置是否安全
- 如果目标位置不安全，自动调整到最近的地面位置
- 添加配置选项让玩家选择是否启用此功能

### 步骤 5：添加配置选项
- 在 ModConfig 中添加 `safeTeleportEnabled` 配置项
- 允许玩家选择是否启用安全传送功能

## 技术细节

### 地面检测算法
```
1. 从玩家当前 Y 坐标开始向下搜索
2. 遍历每个方块，检查是否为固体方块（非空气、非液体）
3. 找到第一个固体方块后，返回其上方一个方块的高度
4. 如果搜索到世界底部仍未找到，返回原 Y 坐标
```

### Minecraft API 使用
- `World.getBlockState(BlockPos)` - 获取方块状态
- `BlockState.isAir()` - 检查是否为空气
- `BlockState.isSolidBlock(World, BlockPos)` - 检查是否为固体方块
- `BlockState.getCollisionShape()` - 获取碰撞箱

## 文件修改清单

1. `src/main/java/com/example/jumprecall/data/JumpPosition.java`
   - 可能添加安全 Y 坐标字段

2. `src/main/java/com/example/jumprecall/manager/JumpHistoryManager.java`
   - 添加 `findSafeGroundY` 方法
   - 修改 `recordJump` 方法

3. `src/main/java/com/example/jumprecall/command/JumpRecallCommand.java`
   - 修改 `teleportPlayer` 方法添加安全检查

4. `src/main/java/com/example/jumprecall/config/ModConfig.java`
   - 添加 `safeTeleportEnabled` 配置项

## 预期效果

- 玩家跳跃时记录的是脚下的地面位置
- 传送时总是传送到安全的地面位置
- 避免传送到空中导致掉落伤害
