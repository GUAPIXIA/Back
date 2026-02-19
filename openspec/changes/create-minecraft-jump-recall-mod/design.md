## Context

This mod is for Minecraft Java Edition 1.21.10, providing players with the ability to track and recall to previous jump positions. The mod will be built using either Forge or Fabric mod loader, which are the two most popular modding platforms for Minecraft Java Edition.

### Constraints
- Must be compatible with Minecraft 1.21.10
- Should work in both single-player and multiplayer environments
- Must not negatively impact game performance
- Should follow Minecraft modding best practices

## Goals / Non-Goals

**Goals:**
- Provide reliable jump position tracking
- Offer intuitive command interface for recalling positions
- Support configurable history size
- Enable persistent storage of jump history
- Maintain good performance even with many players

**Non-Goals:**
- Provide teleportation to arbitrary locations (only to recorded jump positions)
- Add any other gameplay features beyond jump recall
- Support versions older than 1.21.10
- Provide a GUI interface (command-line only initially)

## Decisions

### Mod Loader: Fabric or Forge?
**Decision:** Fabric will be used as the primary mod loader.

**Rationale:**
- Fabric has a more modern API and better documentation for 1.21+
- Fabric typically updates faster for new Minecraft versions
- Fabric has a lighter-weight architecture compared to Forge

**Alternatives considered:**
- Forge: More mature ecosystem, larger mod compatibility, but heavier and slower to update

### Data Storage: In-Memory vs Persistent
**Decision:** Both in-memory and persistent storage will be supported, configurable.

**Rationale:**
- In-memory storage is simple and fast for temporary sessions
- Persistent storage allows history to survive restarts
- Giving users choice provides flexibility

**Implementation:**
- Use JSON format for persistent storage (simple, human-readable)
- Store per-player data in separate files or a single structured file

### Jump Detection: Event-Based
**Decision:** Use Minecraft's player jump event to detect when a player jumps.

**Rationale:**
- Event-based detection is reliable and efficient
- Doesn't require constant polling of player state
- Integrates naturally with Minecraft's existing event system

**Alternatives considered:**
- Polling: Would work but less efficient and potentially less accurate

### Command Structure: Sub-command Pattern
**Decision:** Use a single main command with sub-commands (e.g., `/jump-recall list`, `/jump-recall last`).

**Rationale:**
- Clean and intuitive command structure
- Easy to extend with new sub-commands in the future
- Follows Minecraft command conventions

## Risks / Trade-offs

### Risk: Dimension handling complexity
- **Risk:** Teleporting between dimensions can be complex and may have edge cases
- **Mitigation:** Thoroughly test dimension transitions, fall back to same-dimension only if issues arise

### Risk: Server performance with many players
- **Risk:** On large servers with many players jumping frequently, memory usage could increase
- **Mitigation:** Implement reasonable default limits, allow server admins to configure history size

### Risk: Data corruption in persistent storage
- **Risk:** JSON files could become corrupted if the game crashes while writing
- **Mitigation:** Use atomic write operations (write to temp file first, then rename), keep backups

## Migration Plan

### Deployment Steps
1. Compile the mod for Minecraft 1.21.10
2. Distribute through standard mod platforms (CurseForge, Modrinth)
3. Players install by placing the JAR file in their mods folder

### Rollback Strategy
- If issues are found, players can simply remove the mod JAR file
- No world data is permanently modified, so rollback is safe

## Open Questions

1. Should we add a hotkey for quick recall to last position, in addition to commands?
2. Should we show the coordinates and time of each jump position in the list?
3. Should we add a confirmation prompt before teleporting?
