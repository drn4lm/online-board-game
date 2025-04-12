# Online Multiplayer Board Game (OMG) Application

The objective of this project is to create an online multiplayer board game platform.

Users will be able to create and customize their accounts, play their favourite board games online and view their standings.

This document outlines the steps to set up, build, run, and test the project along with common troubleshooting strategies.

## Prerequisites

1. **Java Development Kit (JDK) 23**
   - Install a JDK 23 distribution. Verify the installation with:
     ```bash
     java -version
     ```
   - Ensure the `JAVA_HOME` environment variable is properly set.

2. **Gradle**
   - Install Gradle or use the Gradle Wrapper provided in this project.
   - To verify a Gradle installation:
     ```bash
     gradle -v
     ```
   - **Note:** Using the wrapper (`./gradlew` on Unix or `gradlew.bat` on Windows) is recommended for consistency.

## Installation

1. **Clone the Repository**
   ```bash
   git clone https://csgit.ucalgary.ca/theophilus.eriata/seng300-w25-project.git
   cd seng300-w25-project
   ```

2. **Ensure Dependencies Are Resolved**
    - Gradle will automatically download the required JavaFX dependencies and testing libraries (`JUnit Jupiter`) from Maven Central.
    - If necessary, refresh dependencies:
      ```bash
      ./gradlew --refresh-dependencies
      ```

## Building the Project
* Compile the project using Gradle:
  ```bash
  ./gradlew build
  ```

This command compiles the code using JDK 23 and applies the necessary compiler arguments to include JavaFX modules (`javafx.base`, `javafx.controls`, `javafx.graphics`, and `javafx.fxml`).

## Running the Project
The project provides two main execution tasks:

1. **Run the Client** Executes the application with arguments for client mode.
    ```bash
    ./gradlew runClient
    ```
    The client task runs `com.omg.entrypoint.MainApplication` with the default parameters (`localhost` and port `6000`).

2. **Run the Server** Executes the application in server mode.
    ```bash
    ./gradlew runServer
    ```
    The server task runs the same main class with arguments (`server` and port `6000`).

## Testing the Project

* To execute the test suite (using JUnit Jupiter):
  ```bash
  ./gradlew test
  ```
* Test reports and logs will detail passed, skipped, or failed tests with standard streams enabled.

## Troubleshooting
1. **Java Version and Path Issues**
    * Confirm that the correct Java version (JDK 23) is installed:
      ```bash
      java -version
      ```
    * Validate that `JAVA_HOME` is correctly set and points to the right JDK.

2. **Gradle Issues**
    * If Gradle commands are not recognized, use the provided Gradle Wrapper (`./gradlew`).
    * For dependency resolution problems, try refreshing dependencies:
      ```bash
      ./gradlew --refresh-dependencies
      ```

3. **JavaFX Module Errors**
    * If you encounter errors related to JavaFX modules, ensure the modules are correctly added via compiler arguments and that your network allows Maven downloads of JavaFX libraries.

4. **Build or Test Failures**
    * Review the console output and the test reports under `build/reports/tests` for detailed error information.
    * Confirm that there are no conflicting versions in your dependency tree.

5. **General Debugging Tips**
    * Run with the --stacktrace flag during builds to get detailed error logs:
      ```bash
      ./gradlew build --stacktrace
      ```
    * For runtime issues, check the configuration on the `runClient` and `runServer` tasks to ensure proper JVM arguments are applied.

# Project Structure

## For Project Iteration 3

### **In the root directory:**

- **team.md**
  - Contains the name and corresponding UCID of each group member.

- **README.md**
  - Contains information about every file's location and their purpose.


### **In the `src/main/java/com.omg/entrypoint` directory:**

  Contains classes related to the running of the application.
  - **ClientEntryPoint.java**
    - Class related to starting the client.
  - **MainApplication.java**
    - Class which is the main entry point for the application.
  - **ServerEntryPoint.java**
    - Class related to starting the server.


### **In the `src/main/java/com.omg/gameframework` directory:**

  Contains classes related to the framework that each game is built upon.
  - **AbstractGameComponent.java**
    - Abstract class which represents a component in the game framework.
  - **GameFramework.java**
    - Abstract class which handles server communication and game specific logic.
  - **GameTimer.java**
    - The timer utilized for all timer related logic in games.


### **In the `src/main/java/com.omg/games` directory:**

  Contains all classes related to the implementation of specific games.
  - **ChessFramework.java**
    - Handles server communication specific to chess.
  - **ConnectFourFramework.java**
    - Handles server communication specific to connect four.
  - **GameManager.java**
    - Class related to managing the list of games on the platform.
  - **TicTacToeFramework.java**
    - Handles server communication specific to tic-tac-toe.


### **In the `src/main/java/com.omg/games/chess` directory:**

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

### **In the `src/main/java/com.omg/games/components` directory:**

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

### **In the `src/main/java/com.omg/games/connectfour` directory:**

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

### **In the `src/main/java/com.omg/games/matchmaking` directory:**

  Contains all the classes related to the game specific implementation of matchmaking.
  - **ChessMatchmakingAlgorithm.java**
    - Algorithm which handles matchmaking for chess.
  - **ConnectFourMatchmakingAlgorithm.java**
    - Algorithm which handles matchmaking for connect four.
  - **IRoomAssignmentAlgorithm.java**
    - Interface for an algorithm that assigns users from a matchmaking queue into rooms.
  - **MatchHistory.java**
    - Class representing the history of a match between two players which has occurred in the past.
  - **MatchmakingManager.java**
    - Class which performs the matchmaking for users on the server.
  - **Room.java**
    - Class representing a game room where the match will be played.
  - **TicTacToeMatchmakingAlgorithm.java**
    - Algorithm which handles matchmaking for tic-tac-toe.

### **In the `src/main/java/com.omg/games/serverhandlers` directory:**

  Contains classes which process requests from the client.
  - **ChatServerHandler.java**
    - Class which handles requests to send an in-game chat message by the client.
  - **MatchmakingServerHandler.java**
    - Class which handles requests to be put into matchmaking by the client.

### **In the `src/main/java/com.omg/games/tictactoe` directory:**

  Contains all the classes related to the game logic of tic-tac-toe.
  - **Board.java**
    - Class representing the board that tic-tac-toe is played on.
  - **Cell.java**
    - Class representing a cell of the tic-tac-toe board.
  - **GameState.java**
    - Enumeration of the different states that a tic-tac-toe game can be in.
  - **Marker.java**
    - Enumeration of the different symbols that a tic-tac-toe player can be.
  - **Move.java**
    - Class representing the placement of a marker by a player.
  - **Player.java**
    - Class related to a tic-tac-toe player.
  - **TicTacToeGame.java**
    - Class which performs the game logic for a game of tic-tac-toe.

### **In the `src/main/java/com.omg/gui` directory:**

  Contains all classes related to the graphical user interface of the application
  - **AbstractLeaderboardController.java**
    - Abstract controller for the GUI leaderboards.
  - **ChatController.java**
    - Controller for the GUI in-game chat.
  - **ChessController.java**
    - Controller for the GUI chess game.
  - **ChessGamepageController.java**
    - Controller for the GUI chess game page.
  - **ChessLeaderboardController.java**
    - Controller for the GUI chess leaderboard.
  - **ConnectFourController.java**
    - Controller for the GUI connect four game.
  - **ConnectFourGamepage.java**
    - Controller for the GUI connect four game page.
  - **ConnectFourLeadereboardController.java**
    - Controller for the GUI connect four leaderboard.
  - **EditProfileController.java**
    - Controller for the GUI menu for a player to edit their profile.
  - **ForgotPasswordPageController.java**
    - Controller for the GUI menu for a user to change their password if forgotten.
  - **GUIUtils.java**
    - Class of GUI utility functions.
  - **HomepageController.java**
    - Controller for the GUI homepage.
  - **LoginPageController.java**
    - Controller for the account login page.
  - **MainpageController.java**
    - Controller for the GUI main page.
  - **ProfileController.java**
    - Controller for the GUI menu for a player's profile.
  - **SearchProfilesController.java**
    - Controller for the GUI menu to search for a player's profile.
  - **SettingsController.java**
    - Controller for the GUI menu for the user's settings.
  - **SignUpPageController.java**
    - Controller for the GUI menu for account sign up.
  - **TicTacToeController.java**
    - Controller for the GUI representation of the tic-tac-toe game.
  - **TicTacToeGamepageController.java**
    - Controller for the GUI tic-tac-toe game page.
  - **TicTacToeLeaderboardController.java**
    - Controller for the GUI tic-tac-toe leaderboard.

### **In the `src/main/java/com.omg/leaderboard` directory:**

  Contains the backend leaderboards for each of the three games.
  - **ChessLeaderboard.java**
    - Handles logic related to the chess leaderboard.
  - **Connect4Leaderboard.java**
    - Handles logic related to the connect four leaderboard.
  - **TicTacToeLeaderboard.java**
    - Handles logic related to the tic-tac-toe leaderboard.

### **In the `src/main/java/com.omg/log` directory:**

  Contains the system to log events.
  - **Log.java**
    - Class to log messages and events.

### **In the `src/main/java/com.omg/network` directory:**

  Contains classes related to the server-client networking architecture.
  - **GameClient.java**
    - Class of a client which interacts with the server.
  - **GameServer.java**
    - Class of the game server which interacts with game clients.
  - **HandlerComponent.java**
    - Annotation used to mark a class as a handler component.
  - **MessageHandler.java**
    - Annotation to mark methods as message handlers for specific message types.
  - **TransmitMode.java**
    - Enumeration representing the modes of transmitting messages.

### **In the `src/main/java/com.omg/profile` directory:**

  Contains all classes relating to the profile of a user.
  - **AccountService.java**
    - Class which handles operations related to user accounts.
  - **GameStats.java**
    - Class storing the game stats of the user for each game.
  - **ProfileIcon.java**
    - Class related to the icons that the user can have for their profile.
  - **Region.java**
    - Enumeration for the different leaderboard regions
  - **User.java**
    - Class representing a user, holds their profile and stats.

### **In the `src/main/java/com.omg/serviceprovider` directory:**

  Contains singletons to provide centralized access to the services.
  - **GameClientService.java**
    - Singleton to provide centralized access to the game client services.
  - **MatchHistoryService.java**
    - Singleton to provide centralized access to the match history services.
  - **MatchmakingService.java**
    - Singleton to provide centralized access to the matchmaking services.
  - **ServiceProvider.java**
    - Singleton to provide centralized access and management of service instances.
  - **UserService.java**
    - Singleton to provide centralized access to the user services.

### **In the `src/main/java/com.omg/types` directory:**

  Contains all classes which represent the result of an action occuring.
  - **Result.java**
    - Class representing a result with a specific status and associated optional payload or error message.
  - **ResultEnum.java**
    - Enumeration of the possible results.
  - **Types.java**
    - Class related to ingoring unused objects.

### **In the `src/main/java/com.omg/usermanagement` directory:**

  Contains classes related to the storage and management of user profiles in the user database.
  - **ProfileService.java**
    - Class interacting with the user database to perform profile related actions.
  - **UserDatabase.java**
    - Database containing all user accounts.
  - **UserDatabaseSerializer.java**
    - Class related to serializing the user database.

### **In the `src/main/java/com.omg/utils` directory:**

  Contains utility functions for the application.
  - **CredentialStorage.java**
    - Utility class for storing and retrieving user credentials locally.
  - **JSONParser.java**
    - A complete JSON parser implemented in Java.
  - **NetworkUtilities.java**
    - Class containing utlity functions related to networking.
  - **PasswordUtilities.java**
    - Class containing utility functions related to password hashing.

### **In the `src/main/java/com.omg.gui` directory:**

  Contains the .fxml and .css files which make up the GUI of the application
  - **Chat.fxml**
    - File used to create the JavaFX GUI for the in-game chat.
  - **Chess.fxml**
    - File used to create the JavaFX GUI for the chess game.
  - **ChessGamepage.fxml**
    - File used to create the JavaFX GUI for the chess game page.
  - **ChessLeaderboard.fxml**
    - File used to create the JavaFX GUI for the chess leaderboard.
  - **ConnectFour.fxml**
    - File used to create the JavaFX GUI for the connect four game.
  - **ConnectFourGamepage.fxml**
    - File used to create the JavaFX GUI for the connect four game page.
  - **ConnectFourLeaderboard.fxml**
    - File used to create the JavaFX GUI for the connect four leaderboard.
  - **EditProfile.fxml**
    - File used to create the JavaFX GUI for the profile editing menu.
  - **ForgotPasswordPage.fxml**
    - File used to create the JavaFX GUI of the page for a user to change their password if they have forgotten it.
  - **Homepage.fxml**
    - File used to create the JavaFX GUI for the in-game chat.
  - **LoginPage.fxml**
    - File used to create the JavaFX GUI for the account login page.
  - **Mainpage.fxml**
    - File used to create the JavaFX GUI for the main page.
  - **Profile.fxml**
    - File used to create the JavaFX GUI for the menu displaying the user's profile.
  - **SearchProfiles.fxml**
    - File used to create the JavaFX GUI for the menu to search for user profiles.
  - **Settings.fxml**
    - File used to create the JavaFX GUI for the settings menu.
  - **SignUpPage.fxml**
    - File used to create the JavaFX GUI for the account sign up page.
  - **style.css**
    - File used to add stylistic elements to the GUI.
  - **TicTacToe.fxml**
    - File used to create the JavaFX GUI for the tic-tac-toe game.
  - **TictactoeGamepage.fxml**
    - File used to create the JavaFX GUI for the tic-tac-toe game page.
  - **TicTacToeLeaderboard.fxml**
    - File used to create the JavaFX GUI for the in-game tic-tac-toe leaderboard.

### **The `src/main/com.omg.gui/assets.images` directory contains all images used in the GUI of the application.**

### **In the `src/main/java/resources` directory:**
  - **bad-words.txt**
    - File containing words which should be blacklisted from the in-game chat.

### **In the `src/test/java/com.omg/gameframework` directory:**

  Contains unit tests for classes related to the framework that each game is built upon.
  - **GameComponentsIntegrationTest.java**
    - Unit tests for the `GameComponentsIntegration.java` class.
  - **GameFrameworkIntegrationTest.java**
    - Unit tests for the `GameFrameworkIntegration.java` class.
  - **GameTimerTest.java**
    - Unit tests for the `GameTimer.java` class.

### **In the `src/test/java/com.omg/games` directory:**

  Contains unit tests for classes related to game logic.
  - **ChessTest**
    - Unit tests for the `ChessGame.java` class.
  - **GameManagerTest**
    - Unit tests for the `GameManager.java` class.
  - **TicTacToeGameTest**
    - Unit tests for the `TicTacToeGame.java` class.

### **In the `src/test/java/com.omg/games/components` directory:**

  Contains unit tests for the classes related to the client game components.
  - **ChatComponentTest**
    - Unit tests for the `ChatComponent` class.

### **In the `src/test/java/com.omg/games/connectfour` directory:**

  Contains unit tests for classes related to the connect four game logic.
  - **CellTest**
    - Unit tests for the connect four implementation of the `Cell.java` class.
  - **ConnectFourBoardTest**
    - Unit tests for the `ConnectFourBoard.java` class.
  - **ConnectFourGameTest**
    - Unit tests for the `ConnectFourGame.java` class.
  - **PlayerTest**
    - Unit tests for the connect four implementation of the `Player.java` class.

### **In the `src/test/java/com.omg/games/matchmaking` directory:**

  Contains unit tests for classes related to the implementation of matchmaking.
  - **MatchmakingManagerTest**
    - Unit tests for the `MatchmakingManager.java` class
  - **RoomTest**
    - Unit tests for the `Room.java` class

### **In the `src/test/java/com.omg/network` directory:**

  Contains unit tests for classes related to the server-client networking architecture.
  - **GameServerIntegrationTest.java**
    - Unit tests for the `GameServerIntegration.java` class.

### **In the `src/test/java/com.omg/profile` directory:**

  Contains unit tests for classes related to the user's profile.
  - **AccountServiceTest.java**
    - Unit tests for the `AccountService.java` class.
  - **UserTest.java**
    - Unit tests for the `UserTest.java` class.

### **In the `src/test/java/com.omg/types` directory:**

  Contains unit tests for classes which represent the result of an action occuring.
  - **ResultTest.java**
    - Unit tests for the `Result.java` class.

### **In the `src/test/java/com.omg/usermanagement` directory:**

  Contains unit tests for classes related to the storage and management of user profiles in the user database.
  - **UserDatabaseSerializerTest.java**
    - Unit tests for the `UserDatabaseSerializer.java` class.
  - **UserDatabaseTest.java**
    - Unit tests for the `UserDatabase.java` class.

### **In the `src/test/java/com.omg/utils` directory:**

  Contains unit tests for utility classes.
  - **JSONParserTest.java**
    - Unit tests for the `JSONParser.java` class.
  - **PasswordUtilitiesTest.java**
    - Unit tests for the `PasswordUtilities.java` class