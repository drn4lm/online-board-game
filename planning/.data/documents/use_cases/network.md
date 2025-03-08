# Network Team Class Diagram

## Game Server

* **initializeServerSocket()**: Initializes the server socket.
* **runServer()**: Starts the server and listens for client connections.
* **shutdownServerSocket()**: Closes the server socket.
* **initializeThreadPool()**: Initializes the thread pool for handling client requests.
* **yieldTimeSlice()**: Yields the time slice to avoid CPU overload.

## Game Client

* **connect()**: Connects to the game server.
* **reconnect()**: Attempts to reconnect to the game server in case of a connection failure.
* **disconnect()**: Disconnects from the game server.

## Client Handler

* **run()**: Processes client requests by reading input and responding with server messages.

## Game Session

* **startSession()**: Starts a new game session.
* **endSession()**: Ends the current game session.
* **broadcastMove()**: Broadcasts a player's move to all participants in the session.

## Network Utilities

* **sendMessage(Socket socket, String message)**: Sends a message to a specified socket.
* **receiveMessage(Socket socket)**: Receives a message from a specified socket.
* **handleError(Exception e)**: Handles any network-related errors.

# Use Case Descriptions

## Establish Connection

* **Use case title**: Establish Connection
* **Iteration**: 1
* **Primary Actor**: Player
* **Goal in context**: To connect to the server and start or join a game.
* **Preconditions**: Player has a game client installed.
* **Trigger**: Player opens the game client and attempts to connect to the server.
* **Scenario**:
  1. Player opens the game client.
  2. Player selects the option to connect to the server.
  3. Game client sends a connection request to the server.
  4. Server accepts the connection and registers the player.
  5. Server sends a confirmation message to the game client.
  6. Player is connected to the server and can start or join a game.
* **Post conditions**: Player is connected to the server.
* **Exceptions**: If the server is unavailable or the connection fails, an error message is displayed to the player.
* **Priority**: High
* **When available**: On game client startup.
* **Frequency of use**: Frequently, whenever a player connects to the game.
* **Channel to actor**: Game client user interface.
* **Secondary actors**: Server
* **Channel to secondary actors**: Network connection
* **Open issues**: Ensure robust error handling for connection failures.

## Movement Replication

* **Use case title**: Movement Replication
* **Iteration**: 1
* **Primary Actor**: Player
* **Goal in context**: To send a move to the server during a game.
* **Preconditions**: Player is connected and in an active game session.
* **Trigger**: Player makes a move in the game.
* **Scenario**:
  1. Player makes a move in the game client.
  2. Game client sends the move to the server.
  3. Server receives the move and validates it.
  4. Server updates the game state with the move.
  5. Server broadcasts the move to all other players in the session.
  6. Other players receive the move update.
* **Post conditions**: Move is registered and broadcasted to other players.
* **Exceptions**: If the move is invalid, an error message is displayed to the player.
* **Priority**: High
* **When available**: During an active game session.
* **Frequency of use**: Frequently, during gameplay.
* **Channel to actor**: Game client user interface.
* **Secondary actors**: Server, Other players
* **Channel to secondary actors**: Network connection
* **Open issues**: Ensure move validation and synchronization between all players.

## Connection Status Monitoring

* **Use case title**: Connection Status Monitoring
* **Iteration**: 1
* **Primary Actor**: Network Administrator
* **Goal in context**: To monitor the status of client connections to the server.
* **Preconditions**: The server is running and clients are connected.
* **Trigger**: Network administrator accesses the server's monitoring interface.
* **Scenario**:
  1. Network administrator accesses the server's monitoring interface.
  2. Server provides the status of all connected clients.
  3. Network administrator reviews the connection status.
* **Post conditions**: The network administrator can see the status of all connected clients.
* **Exceptions**: If there is an error retrieving the status, an error message is displayed.
* **Priority**: Medium
* **When available**: During server operation.
* **Frequency of use**: Occasionally, for monitoring purposes.
* **Channel to actor**: Server monitoring interface.
* **Secondary actors**: None
* **Channel to secondary actors**: None
* **Open issues**: Ensure accurate and up-to-date connection status information.

## Handle Client Disconnect

* **Use case title**: Handle Client Disconnect
* **Iteration**: 1
* **Primary Actor**: Player
* **Goal in context**: To handle disconnections from clients gracefully.
* **Preconditions**: A player is connected to the server.
* **Trigger**: The player disconnects from the server.
* **Scenario**:
  1. The player disconnects from the server.
  2. The server detects the disconnection.
  3. The server updates the list of connected clients.
  4. The server notifies other clients if necessary.
* **Post conditions**: The server handles the disconnection without crashing or affecting other clients.
* **Exceptions**: If the server cannot detect the disconnection, an error message is logged.
* **Priority**: High
* **When available**: During server operation.
* **Frequency of use**: Occasionally, when disconnections occur.
* **Channel to actor**: Network connection
* **Secondary actors**: None
* **Channel to secondary actors**: None
* **Open issues**: Ensure robust disconnection detection and handling.

## Broadcast Server Messages

* **Use case title**: Broadcast Server Messages
* **Iteration**: 1
* **Primary Actor**: Network Administrator
* **Goal in context**: To broadcast messages to all connected clients.
* **Preconditions**: The server is running and clients are connected.
* **Trigger**: The network administrator sends a broadcast message to the server.
* **Scenario**:
  1. Network administrator sends a broadcast message to the server.
  2. The server forwards the message to all connected clients.
  3. Clients receive the broadcast message.
* **Post conditions**: All connected clients receive the broadcasted message.
* **Exceptions**: If a client cannot receive messages, the server logs an error.
* **Priority**: Medium
* **When available**: During server operation.
* **Frequency of use**: Occasionally, for important announcements.
* **Channel to actor**: Server monitoring interface.
* **Secondary actors**: Clients
* **Channel to secondary actors**: Network connection
* **Open issues**: Ensure reliable message delivery to all clients.

## Reconnect Client After Disconnection

* **Use case title**: Reconnect Client After Disconnection
* **Iteration**: 1
* **Primary Actor**: Player
* **Goal in context**: To reconnect to the server after a disconnection.
* **Preconditions**: The player was previously connected and got disconnected.
* **Trigger**: The player attempts to reconnect to the server.
* **Scenario**:
  * Player attempts to reconnect to the server.
  * The server authenticates the player.
  * The server restores the player's session or game state if applicable.
  * The player resumes interaction with the server.
* **Post conditions**: The player reconnects to the server and resumes the game if possible.
* **Exceptions**:
  * If authentication fails, the player is prompted to re-enter credentials.
  * If the game state cannot be restored, the player starts a new session.
* **Priority**: High
* **When available**: During server operation.
* **Frequency of use**: Occasionally, when disconnections occur.
* **Channel to actor**: Game client user interface.
* **Secondary actors**: Server
* **Channel to secondary actors**: Network connection
* **Open issues**: Ensure seamless reconnection and session restoration.

## Log Client Activity

* **Use case title**: Log Client Activity
* **Iteration**: 1
* **Primary Actor**: Network Administrator
* **Goal in context**: To log all client activities for auditing and troubleshooting.
* **Preconditions**: The server is running and clients are connected.
* **Trigger**: A client performs an activity (e.g., sends a move, sends a message).
* **Scenario**:
  1. Client performs an activity.
  2. The server logs the activity with relevant details (timestamp, client ID, activity).
* **Post conditions**: Activities are logged in the server's log files.
* **Exceptions**: If logging fails, the server logs an error message.
* **Priority**: Medium
* **When available**: During server operation.
* **Frequency of use**: Frequently, for all client activities.
* **Channel to actor**: Server logging mechanism.
* **Secondary actors**: None
* **Channel to secondary actors**: None
* **Open issues**: Ensure reliable and comprehensive activity logging.
