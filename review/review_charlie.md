# Flow Chart Improvements

## Authentication Process
- Show what happens after a failed authentication attempt, like retrying or showing an error message.
- Consider adding a password reset option.
- Clarify if the authentication process locks out users after multiple failed attempts.
- There's a clear path for authentication (login and validation), but no mention of a logout function. How does a user terminate their session?
- Right now, "Failed Authentication" is linked to the login page, but what options does the user have? A retry limit, password reset, or an error message should be specified.

## Matchmaking and Networking
- Show what happens if no match is found in matchmaking, like reattempting or notifying the player.
- Add a step for handling disconnections or reconnections during a game session.
- If a player disconnects mid-game, does the system handle reconnections, store the game state, or declare a forfeit?
- Indicate whether a user can cancel matchmaking once it has started.


## Leaderboard and Player Profiles
- Show what happens if a player profile update fails, like retrying or showing an error message.
- Indicate if users get a notification when their leaderboard ranking updates.
- Clarify if profile settings changes are saved immediately or require confirmation.
- Indicate if leaderboard rankings are updated in real-time or periodically.

# Game Logic Use Case Improvements

## Update Current Game State
- Indicate what happens if the game state fails to update due to a network error.
- Clarify how the system confirms game completion before setting state to “completed.”
- Add logic to track whether a move has been successfully committed before updating turn status.

## Hint
- Clarify how hints are generated  (random or pre-written).
- Indicate if hints are tailored to current board state or just general advice.
- State whether there's a limit to how many hints a player can request.
- Mention if hints are available in ranked or only in casual mode.

## Rematch Request
- Specify what happens if both players request a rematch simultaneously.
- Add a timeout for rematch requests. For example how long should a player wait for a reply?
- Consider adding an option to block rematch offers like automatically giving a user the option.
- Explain if the same player colors/pieces are kept in rematch or randomized.

## Determine Match Outcome
- Provide more details on win/draw detection logic for each game (ex. Checkers, Tic Tac Toe).
- Clarify how game handles each match outcome.
- Describe what happens if a win condition check fails due to an error.

# Game Logic Improvements for Class Structure

The game logic does not really talk about how each game works, so here are some suggestions to improve the class structure diagram.
There are all the following suggestions:

## Expanding GameLogic with More Methods
- The GameLogic class should implement specific methods for different types of games rather than relying on a generic structure.
- Instead of a single move() or validateMove() method, consider separate methods like checkWinCondition() and determineValidMoves() for each game type.
- Implement abstract classes or interfaces for different game categories such as if its turned based or maybe add abstract classes specific to each game.

## Game Specific Implementations
- Create specialized classes for each game that extend GameLogic, such as CheckersLogic, TicTacToeLogic, and ConnectFourLogic.
- Each subclass should  have methods specific to its rules, including winning conditions, move validation, and switching turns logic.
- Example:
  - CheckersLogic should include methods like capturePiece(), promoteToKing(), like specific methods to each game.
  - TicTacToeLogic should have checkThreeInARow() and updateBoardState() etc.
  - ConnectFourLogic should implement dropPiece(), checkForVerticalWin(), and checkForDiagonalWin() etc.

## Improving Turn handling
- Introduce a turn timer to prevent long waiting times for a player to make a move.

## Game State Handling and Synchronization
- Implement saveGameState() and loadGameState() methods to allow game resumption after disconnections.
- Introduce a rollback feature to undo the last move in case of errors.

## Expanding Game Customization
- Introduce game settings that allow players to modify rules before starting a match.
- You may implement methods to configure custom board sizes, move timers, and alternative victory conditions, but that an optional thing.

