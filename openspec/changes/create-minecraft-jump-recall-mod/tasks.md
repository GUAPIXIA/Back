## 1. Project Setup

- [x] 1.1 Initialize Fabric mod project for Minecraft 1.21.10
- [x] 1.2 Set up Gradle build configuration
- [x] 1.3 Configure mod metadata (mod.json or fabric.mod.json)
- [x] 1.4 Set up basic mod entry point class

## 2. Jump Position Tracking

- [x] 2.1 Create JumpPosition data class to store coordinates, dimension, and timestamp
- [x] 2.2 Implement JumpHistoryManager to manage per-player jump history
- [x] 2.3 Register player jump event listener
- [x] 2.4 Implement jump detection and position recording logic
- [x] 2.5 Add history size limit enforcement (FIFO removal)

## 3. Recall Commands

- [x] 3.1 Create main command registration class
- [x] 3.2 Implement `/jump-recall list` sub-command to show available positions
- [x] 3.3 Implement `/jump-recall last` sub-command for quick recall
- [x] 3.4 Implement `/jump-recall <index>` sub-command for specific index recall
- [x] 3.5 Implement `/jump-recall clear` sub-command to clear history
- [x] 3.6 Add command validation and error handling
- [x] 3.7 Implement teleportation logic with dimension support

## 4. Configuration

- [x] 4.1 Create configuration data class
- [x] 4.2 Implement JSON file reading/writing for config
- [x] 4.3 Add default configuration values
- [x] 4.4 Implement history size configuration option
- [x] 4.5 Implement persistent storage toggle option
- [x] 4.6 Implement command permission configuration

## 5. Persistent Storage

- [x] 5.1 Create JSON serialization/deserialization for JumpPosition
- [x] 5.2 Implement per-player data file management
- [x] 5.3 Add save/load logic on player join/leave
- [ ] 5.4 Implement atomic write operations to prevent corruption

## 6. Testing & Polish

- [ ] 6.1 Test jump detection accuracy
- [ ] 6.2 Test command functionality in single-player
- [ ] 6.3 Test command functionality in multiplayer
- [ ] 6.4 Test dimension teleportation
- [ ] 6.5 Test persistent storage across restarts
- [ ] 6.6 Test configuration changes
- [ ] 6.7 Performance testing with multiple players
- [ ] 6.8 Add in-game documentation/help messages
