Structure Diagram Feedback

- Returning an integer from a method may not be the best way to deal with error handling
- consider using exceptions for errors or creating an object that contains a boolean value and a message describing the error that you can call in your methods.
- you can also consider using an enum to define certain return messages (success, error, invalid_session etc)


- Void return type could be added to the methods within PlayerHandler or some type of boolean that signifies successful message delivery

- Some method in GameSessionManager that closes the Session upon various triggers could be added
- Instead of treating the session as a string using sessionID, you can introduce a session class that manages the information for each game session that contains all session-related data and operations


- Triggers such as the loss of connection or a forfeit or the end of a match would be ideal to ensure proper memory usage


