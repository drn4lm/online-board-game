The Authentication class is empty, making it unclear how users are verified or if they are even authenticated.
Fix: Add methods like login(username, password), logout(), and verify() or something to authenticate the user.
Also try adding like a backup system to authenticate, like otp or backup questions.

The MatchTimer class manages basic time tracking but does not try to hurry the game up.
Fix: Add autoMoveTimeout() to handle scenarios where a player does not move in time.
Integrate MatchTimer with GameSession so the session can force a turn switch.

* too small to be seen
- all the classes are way too small to be seen. You have to get a microscope to look at the things. 
- The way anyone could fix this is by making different files for different parts, so game logic has different file and etc.

* Game Logic Mistakes

* (CheckersGame & TicTacToeGame classes) – No player authentication inside game logic,
Right now, the games don’t seem to validate whether a move request is coming from an authenticated player or not.
- 
* (CheckersBoard & TicTacToeBoard) – Lack of game state persistence
  - If the player disconnects or leaves, there’s no method to save the game progress. 
  - There should be a method implemented, so if a player does disconnects or if the server does crashes, the game saves it progress for a couple of minutes, if the player doesnt return, the other player wins.

* (CheckersGame: changeTurn() method) – Validating the turn is missing
  - The diagram does not have any methods ensuring that the piece the player is playing is valid or not. For example, a player could play king in a straight line but that is not valid.

* (TicTacToeGame: AIMove array) – AI logic is unclear

