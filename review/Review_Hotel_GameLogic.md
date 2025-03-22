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
  - No details are provided about how the AI makes decisions, this might not be a good idea.

* (CheckersBoard: validateMove() method) – anti cheat
  - The system does not specify how moves are validated to prevent players from making invalid moves. Or does not prevent a player from cheating.

* (GameSession: processMove()) – No concurrency handling
- If multiple players send moves at the same time, there is no indication that the conditions are handled.

* (Server: activeSessions List<GameSession>) – Too many servers might be risky.
- If sessions are not properly cleaned up, the server may run out of memory. Delete the servers that are too old so we can free up some memory.
  ***** Game Logic Improvements *****

* (CheckersGame & TicTacToeGame) – Require authentication for move requests
- Ensure only authenticated users can send game moves. So for example, we don't want user 1 to make moves for user 2. It needs to authenticate in a way that the correct person is making the right move.

* (CheckersBoard & TicTacToeBoard) – Implement game state storage
* Use a database or file system to save game progress and resume if the person disconnects.

* (TicTacToeGame: AIMove array) 
- Use  Monte Carlo methods to make AI more challenging.
- The Monte Carlo definition below is from *GOOGLE*.
- A Monte Carlo simulation is a way to model the probability of different outcomes in a process that cannot easily be predicted due to the intervention of random

* (CheckersBoard: validateMove()) – Server-side move validation
- Ensure all moves are validated in the  server-side before applying them.

- also the game logic class is empty, there should be atleast some methods placed in there. There could be methods like move, up , down
- or other methods like queen, king, and the basic game logic would have. Checking for valid moves and etc 
