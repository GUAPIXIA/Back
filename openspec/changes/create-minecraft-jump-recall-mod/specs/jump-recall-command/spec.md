## ADDED Requirements

### Requirement: Provide recall command interface
The system SHALL provide a command interface for players to recall to previous jump positions.

#### Scenario: Player executes recall command
- **WHEN** a player executes the recall command (e.g., `/jump-recall`)
- **THEN** the system displays a list of available jump positions with timestamps

#### Scenario: Player selects specific jump position
- **WHEN** a player selects a specific jump position from the list
- **THEN** the player is teleported to that jump position

### Requirement: Recall to most recent jump
The system SHALL allow players to quickly recall to their most recent jump position.

#### Scenario: Quick recall to last jump
- **WHEN** a player executes the recall command with a specific argument (e.g., `/jump-recall last`)
- **THEN** the player is immediately teleported to their most recent jump position without showing the list

### Requirement: Recall to specific index
The system SHALL allow players to recall to a jump position by its index number.

#### Scenario: Recall by index
- **WHEN** a player executes the recall command with an index number (e.g., `/jump-recall 2`)
- **THEN** the player is teleported to the jump position at the specified index

### Requirement: Validate recall target
The system SHALL validate that a recall target is valid before teleporting the player.

#### Scenario: Target position no longer exists
- **WHEN** a player attempts to recall to a position that is no longer in the jump history
- **THEN** the system displays an error message and does not teleport the player

#### Scenario: Target dimension unavailable
- **WHEN** a player attempts to recall to a position in a dimension that is not currently loaded or accessible
- **THEN** the system displays an error message and does not teleport the player

### Requirement: Clear jump history
The system SHALL provide a command to clear the player's jump history.

#### Scenario: Clear jump history
- **WHEN** a player executes the clear history command (e.g., `/jump-recall clear`)
- **THEN** all recorded jump positions for that player are removed
