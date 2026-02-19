## ADDED Requirements

### Requirement: Configurable jump history size
The system SHALL allow configuration of the maximum number of jump positions to store per player.

#### Scenario: Default history size
- **WHEN** no custom history size is configured
- **THEN** the system uses a default value (e.g., 10 positions)

#### Scenario: Custom history size
- **WHEN** a custom history size is configured in the mod settings
- **THEN** the system uses the configured value as the maximum history size

### Requirement: Persistent storage option
The system SHALL provide an option to persist jump history between game sessions.

#### Scenario: Persistent storage enabled
- **WHEN** persistent storage is enabled in the configuration
- **THEN** jump history is saved to disk and loaded when the player rejoins

#### Scenario: Persistent storage disabled
- **WHEN** persistent storage is disabled in the configuration
- **THEN** jump history is only stored in memory and cleared when the player disconnects

### Requirement: Command permission configuration
The system SHALL allow configuration of which players can use the recall commands.

#### Scenario: All players can use commands
- **WHEN** the configuration allows all players to use the commands
- **THEN** any player can execute the recall commands

#### Scenario: Only operators can use commands
- **WHEN** the configuration restricts command usage to operators
- **THEN** only server operators can execute the recall commands

### Requirement: Configuration file format
The system SHALL use a standard configuration file format for storing mod settings.

#### Scenario: Configuration file exists
- **WHEN** the mod is loaded and a configuration file exists
- **THEN** the mod loads the settings from the configuration file

#### Scenario: Configuration file missing
- **WHEN** the mod is loaded and no configuration file exists
- **THEN** the mod creates a default configuration file with default values
