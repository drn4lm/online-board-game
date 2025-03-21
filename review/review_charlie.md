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