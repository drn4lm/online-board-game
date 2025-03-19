- Show what happens after a failed authentication attempt, like retrying or showing an error message.
- Make sure the system stores hashed passwords securely and consider adding a password reset option.
- Explain if matchmaking always works through networking or if it sometimes accesses the database directly.
- Show what happens if no match is found in matchmaking, like reattempting or notifying the player.
- Show what happens if a player profile update fails, like retrying or showing an error message.
- Improve the flow for GUI settings so users can easily return to the main menu.
- Add a step for handling disconnections or reconnections during a game session.
- Clarify if the authentication process locks out users after multiple failed attempts.
-  Indicate if users get a notification when their leaderboard ranking updates.
- Clarify if profile settings changes are saved immediately or require confirmation.

## Update Current Game State
- Ensure the game correctly switches turns to prevent skipped moves.
- Add a way to restore the game state if a player disconnects and returns.

## Hint System
-  Set a limit on how many hints a player can use in one game.
-  Decide whether hints should be predetermined or generated later on.

## Rematch Request
-  Prevent duplicate rematch requests if both players send one.
-  Handle cases where a player disconnects after sending or receiving a rematch request.

## Determine Match Outcome
- Double-check that all win conditions work correctly for each game.
- Add a way to handle different game ending situations for example draws.
