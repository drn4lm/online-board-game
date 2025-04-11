
# Instructions To Run:

# Objective:

The objective of this project is to create an online multiplayer board game platform.



# Project Structure

## For Project Iteration 3

**In the root directory:**

- **team.md**
  - Contains the name and corresponding UCID of each group member.

- **README.md**
  - Contains information about every file's location and their purpose.
  
  
**In the `src/main/java/com.omg/entrypoint` directory:**

  Contains classes related to the running of the application.
  - **ClientEntryPoint.java**
    - Class related to starting the client.
  - **MainApplication.java**
    - Class which is the main entry point for the application.
  - **ServerEntryPoint.java**
    - Class related to starting the server.


**In the `src/main/java/com.omg/gameframework` directory:**
  
  Contains classes related to the framework that each game is built upon.
    - **AbstractGameComponent.java**  
      - Abstract class which represents a component in the game framework.
    - **GameFramework.java**
      - Abstract class which handles server communication and game specific logic.
    - **GameTimer.java**
      - The timer utilized for all timer related logic in games.


**In the `src/main/java/com.omg/games` directory:**
    
  Contains all classes related to the implementation of specific games.
  - **ChessFramework.java**
    - Handles server communication specific to chess.
  - **ConnectFourFramework.java**
    - Handles server communication specific to connect four.
  - **GameManager.java**
    - Class related to managing the list of games on the platform.
  - **TicTacToeFramework.java**
    - Handles server communication specific to tic-tac-toe.
    
  
**In the `src/main/java/com.omg/games/chess` directory:**
  
  Contains all the classes related to the game logic of chess.
  - **Bishop.java**
    - Class related to the bishop chess piece.
  - **ChessBoard.java**
    - Class related to the board that chess is played on.
  - **ChessGame.java**
    - Class which handles chess game logic.
  - **ChessPiece.java**
    - Abstract class representing a chess piece.
  - **Direction.java**
    - Enumeration of the eight cardinal and ordinal directions.
  - **GameStatus.java**
    - Enumeration of the different game statuses a chess game can have.
  - **King.java**
    - Class related to the king chess piece.
  - **Knight.java**
    - Class related to the knight chess piece.
  - **Pawn.java**
    - Class related to the pawn chess piece.
  - **PieceColor.java**
    - Enumeration of the colours a chess piece can have.
  - **PieceType.java**
    - Enumeration of the different types that a chess piece can be.
  - **Player.java**
    - Class relating to a chess player.
  - **Queen.java**
    - Class related to the queen chess piece.
  - **Rook.java**
    - Class related to the rook chess piece.
  - **Vector2.java**
    - Class used to represent a 2-dimensional vector.

**In the `src/main/java/com.omg/games/components` directory:**

  Contains all game client components.  
  - **ChatComponent.java**
    - Client side class facilitating interaction between the server and the client for in-game chat.
  - **ChessMoveComponent**
    - Client side class facilitating interaction between the server and the client for chess.
  - **ConnectFourMoveComponent**
    - Client side class facilitating interaction between the server and the client for connect four.
  - **LeaderboardComponent**
    - Client side class facilitating interaction between the server and the client for leaderboard.
  - **TicTacToeMoveComponent**
    - Client side class facilitating interaction between the server and the client for tic-tac-toe.

**In the `src/main/java/com.omg/games/connectfour` directory:**

  Contains all the classes related to the game logic of connect four.  
  - **Cell.java**
    - Class representing a cell in the connect four game board.
  - **Checker.java**
    - Class representing the checker pieces dropped into the connect four game board.
  - **Colour.java**
    - Enumeration representing the colour of a connect four checker.
  - **ConnectFourBoard.java**
    - Class related to board altering game logic.
  - **ConnectFourGame.java**
    - Class which handles connect four game logic.
  - **GameStatus.java**
    - Enumeration which represents the possible statuses of a game of connect four.
  - **Player.java**
    - Class related to a connect four player.

**In the `src/main/java/com.omg/games/matchmaking` directory:**

  Contains all the classes related to the game specific implementation of matchmaking.
  - **ChessMatchmakingAlgorithm**
    - Algorithm which handles matchmaking for chess.
  - **ConnectFourMatchmakingAlgorithm**
    - Algorithm which handles matchmaking for connect four.
  - **IRoomAssignmentAlgorithm**
    - Interface for an algorithm that assigns users from a matchmaking queue into rooms.
  - **MatchHistory**
    - Class representing the history of a match between two players which has occurred in the past.
  - **MatchmakingManager**
    - Class which performs the matchmaking for users on the server.
  - **Room**
    - Class representing a game room where the match will be played.
  - **TicTacToeMatchmakingAlgorithm**
    - Algorithm which handles matchmaking for tic-tac-toe.

**In the `src/main/java/com.omg/games/serverhandlers` directory:**

  Contains classes which process requests from the client.  
  - **ChatServerHandler**
    - Class which handles requests to send an in-game chat message by the client.
  - **MatchmakingServerHandler**
    - Class which handles requests to be put into matchmaking by the client.

**In the `src/main/java/com.omg/games/tictactoe` directory:**

  Contains all the classes related to the game logic of tic-tac-toe.
  - **Board**
    - Class representing the board that tic-tac-toe is played on.
  - **Cell**
    - Class representing a cell of the tic-tac-toe board.
  - **GameState**
    - Enumeration of the different states that a tic-tac-toe game can be in.
  - **Marker**
    - Enumeration of the different symbols that a tic-tac-toe player can be.
  - **Move**
    - Class representing the placement of a marker by a player.
  - **Player**
    - Class related to a tic-tac-toe player.
  - **TicTacToeGame**
    - Class which performs the game logic for a game of tic-tac-toe.

**In the `src/main/java/com.omg/gui` directory:**
  
  Contains all classes related to the graphical user interface of the application
  - **AbstractLeaderboardController**
    - Abstract controller for the GUI leaderboards.
  - **ChatController**
    - Controller for the GUI in-game chat.
  - **ChessGamepageController**
    - Controller for the GUI chess game page.
  - **ConnectFourController**
    - Controller for the GUI connect four game.
  - **ConnectFourGamepage**
    - Controller for the GUI connect four game page.
  - **ConnectFourLeadereboardController**
    - Controller for the GUI connect four leaderboard.
  - **EditProfileController**
    - Controller for the GUI menu for a player to edit their profile.
  - **ForgotPasswordPageController**
    - Controller for the GUI menu for a user to change their password if forgotten.
  - **GUIUtils**
    - Class of GUI utility functions.
  - **HomepageController**
    - Controller for the GUI homepage.
  - **LoginPageController**
    - Controller for the account login page.
  - **MainpageController**
    - Controller for the GUI main page.
  - **ProfileController**
    - Controller for the GUI menu for a player's profile.
  - **SearchProfilesController**
    - Controller for the GUI menu to search for a player's profile.
  - **SettingsController**
    - Controller for the GUI menu for the user's settings.
  - **SignUpPageController**
    - Controller for the GUI menu for account sign up.
  - **TicTacToeController**
    - Controller for the GUI representation of the tic-tac-toe game.
  - **TicTacToeGamepageController**
    - Controller for the GUI tic-tac-toe game page.
  - **TicTacToeLeaderboardController**
    - Controller for the GUI tic-tac-toe leaderboard.

The `src/main/assets` directory contains
  - **bad-words.txt** 
    - File containing words which should be blacklisted from the in-game chat.

