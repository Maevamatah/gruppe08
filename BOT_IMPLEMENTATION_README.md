# Bot Implementation for Cosmic Eidex Game

## Overview
This document describes the complete bot implementation for the Cosmic Eidex card game. Bots can replace human players in game rooms and play automatically with different difficulty levels.

## Features

### Bot Difficulty Levels
- **Easy (0)**: Bots play random cards
- **Medium (1)**: Bots follow suit rules and play randomly within valid cards
- **Hard (2)**: Bots use strategic thinking to try to win tricks

### Bot Integration
- Bots are fully integrated into the player array
- Bots can be added during room creation or later
- Bots automatically make moves when it's their turn
- Bots handle both trump selection and card playing

## Implementation Details

### Server-Side Changes

#### Room.java
- Modified to store bots in the same player array as human players
- Added `addBot(int difficulty)` method
- Added `handleBotMove()` method for bot turn handling
- Added `isCurrentPlayerBot()` method to check if current player is a bot
- Added `getPlayerNames()` method that returns proper names for both humans and bots

#### Bot.java
- Updated constructor to accept difficulty parameter
- Fixed `makeMove()` method to work with the new Room structure
- Added `getPlayerIndex()` method to find bot's position in room
- Removed duplicate game logic (now handled by Room class)
- Added getter/setter for difficulty

#### Server.java
- Updated `handleCreateRoom()` to accept bot parameters
- Updated `handleAddBot()` to accept difficulty parameter
- Added bot move handling in `handlePlayCard()` and `handleSetTrump()`
- Updated all game state broadcasts to handle bot names properly

### Client-Side Changes

#### CreateRoomScene.java
- Modified to send bot information to server during room creation
- Bot checkboxes and difficulty selections are now properly transmitted

#### NetworkManager.java
- Added `addBot(int difficulty)` method
- Updated to handle the new createRoom message format

#### CosmicEidexGameScene.java
- Updated to handle bot names in player lists
- Added timer-based system for bot move detection

#### EditRoomScene.java
- Added bot addition functionality
- Integrated with NetworkManager for bot operations

## Usage

### Creating a Room with Bots
1. Go to "Create Room" scene
2. Enter room name
3. Check "Bot Nr. 1" and/or "Bot Nr. 2" checkboxes
4. Select difficulty levels for each bot (Easy/Medium/Hard)
5. Click "Create"

### Adding Bots to Existing Room
1. Go to "Edit Room" scene
2. Click "Add Bot" button
3. Bot will be added with medium difficulty by default

### Bot Behavior

#### Trump Selection
- Bots randomly choose from available suits (♠, ♥, ♦)
- Only the last player (index 2) can choose trump

#### Card Playing
- **Easy**: Plays random valid cards
- **Medium**: Follows suit rules, plays randomly within valid cards
- **Hard**: Tries to win tricks by playing the best available card

#### Game Flow
1. When it's a bot's turn, the server automatically calls `handleBotMove()`
2. Bot makes its move (trump selection or card playing)
3. Game state is updated and broadcast to all players
4. If the next player is also a bot, the process repeats

## Testing

### BotIntegrationTest.java
A simple test file is provided to verify bot functionality:
```java
// Run this to test basic bot integration
java BotIntegrationTest
```

### Manual Testing
1. Start the server
2. Start the client
3. Create a room with bots
4. Join the room
5. Start the game
6. Observe bot behavior

## Technical Notes

### Bot Identification
- Bots are identified by having `null` user objects
- Bot names are displayed as "Bot 1", "Bot 2", etc.
- Server handles bot names specially in game state messages

### Game State Synchronization
- Bot moves are automatically synchronized across all clients
- Game state updates include proper bot names
- Trick completion and scoring work the same for bots and humans

### Error Handling
- Bot moves are validated using the same rules as human moves
- Invalid bot moves are prevented at the server level
- Bot difficulty can be changed during runtime

## Future Enhancements

### Potential Improvements
1. **AI Improvements**: More sophisticated bot strategies
2. **Difficulty Tuning**: Fine-tune difficulty levels
3. **Bot Personalities**: Different playing styles for bots
4. **Learning Bots**: Bots that adapt to player strategies
5. **Bot Statistics**: Track bot performance and win rates

### Configuration Options
1. **Bot Names**: Allow custom bot names
2. **Bot Avatars**: Visual representation for bots
3. **Bot Chat**: Bots that send chat messages
4. **Bot Spectators**: Bots that watch games without playing

## Troubleshooting

### Common Issues
1. **Bots not moving**: Check if bot is properly added to room
2. **Game state not updating**: Verify server is broadcasting updates
3. **Bot names not showing**: Check game state message format
4. **Difficulty not working**: Verify difficulty parameter is being passed correctly
5. **Only one bot plays**: Fixed with improved bot move chaining
6. **Second player can't join**: Fixed with proper human player counting

### Recent Fixes
1. **Bot Move Chaining**: Bots now properly chain their moves until it's a human's turn
2. **Player Counting**: Added `getHumanPlayerAmount()` to distinguish between humans and bots
3. **Bot Game Logic**: Fixed bot card playing to work directly with room state
4. **Infinite Loop Prevention**: Added iteration limits to bot move handling
5. **Game Flow Stability**: Fixed game stopping issues with improved bot move handling
6. **Second Player Integration**: Fixed second player joining ongoing games and receiving cards
7. **Enhanced Debugging**: Added comprehensive logging for bot moves and game state changes
8. **Trick Completion Fix**: Fixed bot move handling to continue properly after trick completion when next player is also a bot

### Debug Information
- Server logs show bot move decisions
- Client logs show game state updates
- Bot integration test provides basic verification
- Bot fix test verifies the recent fixes 