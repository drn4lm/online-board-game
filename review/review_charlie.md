-----

## Networking Use Case Improvements

# Join a multiplayer game (client-server model):

1. specify fallback mechanism if an existing session is unavailable (e.g., retry logic, queue)
2. clarify timeout handling (eg. dynamic timeouts based on server load)
3. add security verification for game join requests (eg. authentication)

# Multiplayer Game State Update (Client-Server Model)

1. add logic to handle simultaneous actions and conflict resolution.
2. address state synchronization delay (e.g., manage delayed updates from clients).
3. implement action validation before committing updates.
4. specify process for handling failed state updates due to network error.

# Hint System

1. clarify how hints are generated (random or pre-written).
2. specify if hints are tailored to current game state or general advice.
3. indicate if there’s a limit to the number of hints a player can request.
4. state whether hints are available in ranked mode or only casual mode.

# Rematch Request Handling

1. define behavior when both players request a rematch simultaneously.
2. add a timeout for rematch requests (e.g., how long should a player wait).
3. consider adding an option to block rematch offers.
4. clarify if player colors/pieces are kept or randomized in rematch.

# Determine Match Outcome

1. specify win/draw detection logic for each game (e.g., Checkers, Tic-Tac-Toe).
2. clarify handling of match outcomes (win, loss, draw, disconnect).
3. describe actions if win condition check fails due to error.

-----

# Charlie Network Structure Diagram Review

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
>>>>>>> review/review_charlie.md
