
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




 

The `src/main/assets` directory contains
  - **bad-words.txt** 
    - File containing words which should be blacklisted from the in-game chat.

