# Review for Group Charlie

# General Class Diagram Review

## Strengths
- The diagram is well-structured, easy to follow and a clear separation of components like the GUI, Server, Game Logic, and Database. This makes it much easier to understand how everything fits together.
 
- Great use of labels and annotations, they help in clarifying what each part of the system does.

- The overall flow of the data from authentication to game session management and database interaction is well organized and logically presented.

## Weaknesses
- Some of the connections between components aren’t entirely clear especially if we look at the relationship between NetworkManager, ServerController, and Game Session Manager. It would be better if you refined these interactions to make the structure more transparent.

- There’s no clear indication of how data flows between different parts of the system. For example, look at how exactly does the AuthHandler communicate with NetworkManager? Does it use HTTP, WebSockets, or something else? Adding this information would make the diagram much clearer.

- The dashed lines are a bit inconsistent, which makes it tricky to figure out between the informational flow and functional connections. Standardizing the way lines are used would improve readability.

## Diagram Corrections / Changes:
- Clarify the NetworkManager’s Role: Since the NetworkManager connects to multiple components, it would be helpful to clearly define how it interacts with ServerController and how it directs traffic within the system.
- Indicate Communication Protocols: If the components are communicating by REST APIs, WebSockets, or another protocol, then adding a small notation to show this would help clarify the system’s design.
- Improve Label Consistency: Some labels describe actions like "Processes login/logout requests", while others describe components. You should keep the labeling style consistent across the whole diagram so it is easier to understand.

## Feature Suggestions

- It would be really helpful if the players could reconnect to their game session after a disconnect instead of losing progress. There should be a system to store game states either in a database or using an in-memory solution like Redis would make the experience much smoother.

- Since you already have a Match History table, why not go one step further and store individual moves? This way, players could replay past games, review their strategies, and even learn from their mistakes.

## Risks:
- Since the NetworkManager is responsible for routing all the traffic, there’s a risk it could get overloaded when many players join. You might want to think about load balancing to keep things running smoothly, especially during peak times.

- _Handling disconnections_: Right now, it’s unclear what happens if a player disconnects mid-game. Does the game pause? Does it reset? Or does it keep running? Having a clear timeout and reconnection strategy would improve the experience for players.
 
## Suggested Fixes

- Introduce a session timeout/reconnect policy so that players can resume their game if they disconnect unexpectedly.
- Consider distributing game sessions across multiple servers to prevent overload and improve scalability if the game grows in popularity.

# _Flow Chart Potential Improvements_

## Authentication Process
- Show what happens after a failed authentication attempt, like retrying or showing an error message.
- Consider adding a password reset option.
- Clarify if the authentication process locks out users after multiple failed attempts.
- There's a clear path for authentication (login and validation), but no mention of a logout function. How does a user terminate their session?
- Right now, "Failed Authentication" is linked to the login page, but what options does the user have? A retry limit, password reset, or an error message should be specified.

## Matchmaking and Networking
- Show what happens if no match is found in matchmaking, like reattempting or notifying the player.
- If a player disconnects mid-game, does the system handle reconnections, store the game state, or declare a forfeit?
- Indicate whether a user can cancel matchmaking once it has started.

## Leaderboard and Player Profiles
- Show what happens if a player profile update fails, like retrying or showing an error message.
- Indicate if users get a notification when their leaderboard ranking updates.
- Clarify if profile settings changes are saved immediately or require confirmation.
- Indicate if leaderboard rankings are updated in real-time or periodically.

# _Game Logic Use Case Potential Improvements_

## Update Current Game State
- Indicate what happens if the game state fails to update due to a network error.
- Clarify how the system confirms game completion before setting state to “completed.”
- Add logic to track whether a move has been successfully committed before updating turn status.

## Hint
- Clarify how hints are generated  (random or pre-written).
- Indicate if hints are tailored to current board state or just general advice.
- State whether there's a limit to how many hints a player can request.
- 
## Rematch Request
- Specify what happens if both players request a rematch simultaneously.
- Add a timeout for rematch requests. For example how long should a player wait for a reply?
- Consider adding an option to block rematch offers like automatically giving a user the option.
- Explain if the same player colors/pieces are kept in rematch or randomized.

## Determine Match Outcome
- Provide more details on win/draw detection logic for each game (ex. Checkers, Tic Tac Toe).
- Clarify how game handles each match outcome.
- Describe what happens if a win condition check fails due to an error.

# _Game Logic Improvements for Class Structure_

The game logic does not really talk about how each game works, so here are some suggestions to improve the class structure diagram.
There are all the following suggestions:

## Expanding Game Logic with More Methods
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

## Improving Turn Handling
- Introduce a turn timer to prevent long waiting times for a player to make a move.

## Game State Handling
- Implement saveGameState() and loadGameState() methods to allow game resumption after disconnections.
- Introduce a rollback feature to undo the last move in case of errors.

## Some optional suggestions
- Introduce game settings that allow players to modify rules before starting a match.
- You may implement methods to configure custom board sizes, move timers, and alternative victory conditions, but that an optional thing.

## Network Structure & Overview Diagram Review

# Network Structure Diagram Feedback:

1. DatabaseConnector should implement validation checks to prevent duplicate entries and ensure data integrity.
2. MessageParser lacks a standardized message schema—consider using Protocol Buffers or a structured JSON format.
3. GameSessionManager uses a generic Object for session storage—introducing a structured session class could improve efficiency and scalability.

# Network Overview Diagram Feedback:

1. NetworkManager handles all traffic, which could create a bottleneck—consider load balancing or multithreading.
2. AuthHandler lacks explicit session management—using session tokens (JWTs) could improve security.
3. Game Logic does not appear to have an abstraction layer—a base Game class could simplify adding new games.
4. Error handling and monitoring are missing—centralized logging and automated monitoring could improve debugging and performance tracking.

# _Networking Use Case Potential Improvements_

## Join a multiplayer game (client-server model):

- Specify fallback mechanism if an existing session is unavailable (e.g., retry logic, queue)
- Clarify timeout handling (eg. dynamic timeouts based on server load)
- Add security verification for game join requests (eg. authentication)

## Multiplayer Game State Update (Client-Server Model)

- Add logic to handle simultaneous actions and conflict resolution.
- Address state synchronization delay (e.g., manage delayed updates from clients).
- Implement action validation before committing updates.
- Specify process for handling failed state updates due to network error.

## Hint System

- Clarify how hints are generated (random or pre-written).
- Specify if hints are tailored to current game state or general advice.
- Indicate if there’s a limit to the number of hints a player can request.
- State whether hints are available in ranked mode or only casual mode.

## Rematch Request Handling

- Define behavior when both players request a rematch simultaneously.
- add a timeout for rematch requests (e.g., how long should a player wait).
- consider adding an option to block rematch offers.
- clarify if player colors/pieces are kept or randomized in rematch.

## Determine Match Outcome

- specify win/draw detection logic for each game (e.g., Checkers, Tic-Tac-Toe).
- clarify handling of match outcomes (win, loss, draw, disconnect).
- describe actions if win condition check fails due to error.

# _GUI Structure Review_

## Strengths
- The diagram has a well organized structured and does a great job of clearly defining different GUI components and how they interact with GUIManager.

- The way you use inheritance is impressive, not only that but the way CheckersView, TicTacToeView, and ConnectFourView inherit from AbstractGameView is a great design choice. This keeps the code clean and reusable all while making sure consistency across different game views.

- The structure diagram has clear functionality, each view has well-labeled attributes and methods, making it easier to understand what each screen is responsible for and how it works.

## Areas for Improvement
- Clarify the GUIManager’s Role, since we know that the GUIManager is responsible for switching screens, it would help to specify how exactly it manages scene transitions. Does it store a history of previous screens for easy navigation?

- There is barely any interaction flow, even though it’s clear how the classes are structured, the diagram doesn’t really show how user actions trigger transitions between views. For example, does MainMenuView directly call switchScene(), or does it pass the request through another method?

- The dashed lines could be more defined, for example some connections use dashed lines, but it’s not entirely clear whether they represent dependencies, data flow, or event triggers. A small explanation would make the diagram easier to follow.

## Suggested Improvements
- Clarify the role of a manager, since it’s the central controller for UI navigation, adding a short note on its role in managing transitions and switching screens would make the diagram even clearer.

- Does GameMenuView directly change the scene, or does it send a request to GUIManager? Adding a simple flow indicator would make interactions between views easier to follow.

- Some methods are descriptive actions, like handleSubmitLoginInfoButton(), while others describe display functions like displayGameMatchList(). I would advise to keep a consistent naming style so that it would improve readability.

## Risks
_Planning & Risk Assessment_
- If multiple views need to interact with GUIManager, there’s a risk that the scene-switching logic could become difficult to manage. To prevent issues like this, keep a structured navigation flow.

- There is no error handling for invalid user actions, for example what happens if a player tries to join a match that no longer exists?, this could lead to crashes. Adding some error handling and a simple message to let the user know would make the experience much smoother.

## Suggested Fixes
- Add a state management system inside GUIManager to track active views and previous states.
- There should be error pop-ups for views like JoinMatchView and GameOutcomeView to handle situations where data might be missing or outdated.

# _Charlie Network Structure Diagram Review_

## Structure Diagram Feedback

- Returning an integer from a method may not be the best way to deal with error handling
- consider using exceptions for errors or creating an object that contains a boolean value and a message describing the error that you can call in your methods.
- you can also consider using an enum to define certain return messages (success, error, invalid_session etc)

- Void return type could be added to the methods within PlayerHandler or some type of boolean that signifies successful message delivery

- Some method in GameSessionManager that closes the Session upon various triggers could be added
- Triggers such as the loss of connection or a forfeit or the end of a match would be ideal to ensure proper memory usage

- Instead of treating the session as a string using sessionID, you can introduce a session class that manages the information for each game session that contains all session-related data and operations


## Feature Requests

- A spectating feature to watch ongoing games if the players allow it so that friends can watch eachother play

- Feedback on completed matches on where players could have done better, where they excelled, etc.

- Upon error, an option to report the error to the developers so that it may be properly handled and fixed

- Should your opponent accidentally disconnect, a timed waiting state for the remaining player could be implemented while waiting for the opponent to reconnect but counting it as a forfeit/draw

# Feedback on GUI Class Structure Review

## General Critique of the Design

**Strengths:**

_Modularity_: The separation of views (e.g., ProfileSettingsView, GameMenuView, MainMenuView) and controllers (e.g., CheckersController, TicTacToeController) demonstrates good modularity and adherence to the separation of concerns principle.

_Reusability_: The use of abstract classes like AbstractGameView promotes code reuse across different game views (CheckersView, TicTacToeView, ConnectFourView).

_Functionality Coverage_: The design covers a wide range of functionalities, including user authentication, game management, and profile settings, which shows a comprehensive understanding of the system requirements.

**Weaknesses:**

_Inconsistent Naming Conventions_: There are inconsistencies in naming conventions (e.g., returnToGameMenuButton vs. viewProfileButton). This reduces code readability and maintainability.
Tight Coupling: most of the views are tightly coupled with their respective buttons and actions, which could make testing and future modifications difficult.
Lack of Error Handling: The design does not adequately address error handling, such as invalid user input or failed network requests (e.g., in CreateAccountView or JoinMatchView).

## Diagram Corrections / Changes

_**Areas for improvement**_:

_Missing Relationships_: The relationship between GUIManager and the various views (e.g., MainMenuView, GameMenuView) is not clearly defined. We recommend adding aggregation or composition relationships to clarify this.

Incorrect Method Placement: The method updateBoard(int[][]) is duplicated across CheckersView, TicTacToeView, and ConnectFourView. This method should be moved to the AbstractGameView class to avoid redundancy.

Ambiguous Methods: Some methods, such as handleWinner() and handleChatInput(), are not clearly defined in terms of their responsibilities. We recommend adding comments or breaking them into smaller, more specific methods.

## Feature Requests

_Input Validation_: Add input validation for user interactions (e.g., login fields, profile settings) to ensure data integrity and improve user experience.

_Error Handling_: Implement robust error handling mechanisms, such as displaying error messages for invalid inputs or failed actions (e.g., failed login attempts).

## Constructive Feedback

_Improve Readability_: Adopt consistent naming conventions (e.g., camelCase for variables and methods) and add comments to explain complex logic.

_Reduce Coupling_: Use interfaces or dependency injection to decouple views from their actions (e.g., GameMenuView from viewLeaderboardOnAction()). This will make the code more testable and maintainable.

_Enhance Error Handling_: Incorporate error handling mechanisms, such as try-catch blocks or custom exceptions, to manage unexpected scenarios gracefully.

_Follow Design Patterns_: Consider using the Model-View-Controller (MVC) or Model-View-View Model (MVVM) pattern to further separate concerns and improve scalability.

## Additional Observations

_ProfileSettingsView_: The bioField and profilePicture fields are well-defined, but the saveChangesButton action could benefit from input validation to ensure valid data is saved.

_GameOutcomeView_: The requestRematchButton and returnToGameMenuButton actions are clear, but the displayWinStatus method could be expanded to include more detailed game outcome information.

_MainSettingsView_: The brightnessSlider and soundSlider are good additions, but the saveChangesButton action should include validation to ensure settings are within acceptable ranges.

_GUIManager_: The switchScene(newScene: JPanel) method is a good design choice for managing view transitions, but it could be enhanced to handle errors during scene switching.
 


