## ADDED Requirements

### Requirement: Track player jump positions
The system SHALL automatically track and record the starting position of each player's jump.

#### Scenario: Player performs a jump
- **WHEN** a player initiates a jump (presses jump key while on ground)
- **THEN** the system records the player's current X, Y, Z coordinates and dimension

#### Scenario: Player jumps multiple times
- **WHEN** a player performs multiple consecutive jumps
- **THEN** each jump's starting position is recorded as a separate entry

### Requirement: Store jump history with configurable limit
The system SHALL maintain a history of recent jump positions, up to a configurable maximum number.

#### Scenario: Jump history reaches limit
- **WHEN** the jump history reaches the configured maximum size
- **THEN** the oldest jump entry is removed to make space for the new one

#### Scenario: Jump history within limit
- **WHEN** the jump history has fewer entries than the configured maximum
- **THEN** new jump entries are added without removing existing ones

### Requirement: Associate jump positions with player
The system SHALL associate each recorded jump position with the specific player who made the jump.

#### Scenario: Multiple players jump
- **WHEN** multiple players are jumping simultaneously
- **THEN** each player's jump positions are stored independently

#### Scenario: Player disconnects and reconnects
- **WHEN** a player disconnects from the server and later reconnects
- **THEN** their jump history is preserved if persistent storage is enabled
