# Authentication and Profile Use Case Diagram

## User Registration

* **Use case title**: User Registration
* **Iteration**: 1
* **Primary Actor**: New Player
* **Goal in context**: The new player wants to create a local profile to participate in multiplayer game sessions on their machine.
* **Preconditions**:
  - The game application is installed and running on the player's computer.
  - The player does not have an existing local profile.
* **Trigger**: The player selects the "Create Profile" option from the game's main menu.
* **Scenario**:
  1. The player clicks on "Create Profile."
  2. The system prompts the player to enter required information:
     - Name
     - Username
     - Password
     - Email
     - Region
     - Five security questions
  3. The player provides the required information.
  4. The system securely stores the password by hashing it.
  5. The system creates a new profile with the provided information.
  6. The system saves the profile on the server.
  7. The system confirms profile creation to the player.
  8. The player is redirected to the main menu, now logged in with their new profile.
* **Post conditions**:
  - A new profile is created and stored in a server-side database.
  - The player is logged in and can access game features.
* **Exceptions**:
  1. **Username Already Exists**:
     - The system checks if the username is unique.
     - If the username is already taken, the system prompts the player to choose a different one.
  2. **Invalid Input Data**:
     - If any required field is missing or invalid (e.g., incorrect email format), the system highlights the issue and requests correction.
  3. **Weak Password**:
     - If the password doesn't meet security criteria (length, complexity), the system instructs the player to choose a stronger password.
* **Priority**: High
* **When available**: Version 1.0 (Initial Release)
* **Frequency of use**: Once per new player
* **Channel to actor**: Game application GUI
* **Secondary actors**: None
* **Channel to secondary actors**: N/A
* **Open issues**:
  - Determine the password complexity requirements.
  - Decide whether email verification is necessary for a local profile.
  - Establish how profile data is securely stored.

---

## User Login

* **Use case title**: User Login
* **Iteration**: 1
* **Primary Actor**: Player
* **Goal in context**: The player wants to log into their local profile to access multiplayer functionalities and personal game statistics.
* **Preconditions**:
  - The player has an existing local profile.
  - The player is at the game's main menu.
* **Trigger**: The player selects the "Login" option from the main menu.
* **Scenario**:
  1. The player clicks on "Login."
  2. The system prompts for the username and password.
  3. The player enters their username and password.
  4. The system retrieves the stored credentials for the username.
  5. The system validates the player's credentials.
  6. If the validation is successful, the system logs the player in.
  7. The player accesses their profile and game features.
* **Post conditions**:
  - The player is authenticated and has access to their profile.
  - The player's session is active.
* **Exceptions**:
  1. **Invalid Credentials**:
     - If the username doesn't exist or the password is incorrect, the system notifies the player and allows them to retry.
  2. **Account Locked**:
     - After multiple failed login attempts, the system may lock the profile and prompt the player to reset their password.
* **Priority**: High
* **When available**: Version 1.0 (Initial Release)
* **Frequency of use**: High
* **Channel to actor**: Game application GUI
* **Secondary actors**: None
* **Channel to secondary actors**: N/A
* **Open issues**:
  - Implement account lockout policies after repeated failed attempts.
  - Decide whether to offer a "Remember Me" feature for auto-login.

---

## Start Game Server (Host Multiplayer Session)

* **Use case title**: Start Game Server (Host Multiplayer Session)
* **Iteration**: 1
* **Primary Actor**: Host Player
* **Goal in context**: The player wants to host a multiplayer game session by starting a game server on their machine.
* **Preconditions**:
  - The player is logged into their profile.
  - The player's network allows incoming connections on the chosen port.
* **Trigger**: The player selects "Host Game" from the multiplayer menu.
* **Scenario**:
  1. The player clicks on "Host Game."
  2. The system prompts the player to enter a port number or selects a default port.
  3. The system initializes the game server with the provided address and port.
  4. The system starts listening for client connections.
  5. The server displays its IP address and port to the host player.
  6. The player shares the IP and port with friends who wish to join.
  7. The system accepts incoming connections and handles them appropriately.
* **Post conditions**:
  - The game server is running and accepting client connections.
  - The host player is ready to start the game once players join.
* **Exceptions**:
  1. **Port Already in Use**:
     - The system notifies the player and prompts for a different port.
  2. **Network Error**:
     - If the server fails to start due to network issues, the system informs the player.
  3. **Maximum Connections Reached**:
     - The server limits the number of connections based on available resources and informs additional players if the limit is reached.
* **Priority**: High
* **When available**: Version 1.0 (Initial Release)
* **Frequency of use**: Moderate to High
* **Channel to actor**: Game application GUI
* **Secondary actors**: Joining Players
* **Channel to secondary actors**: Network sockets
* **Open issues**:
  - Define the maximum number of players per session.
  - Implement NAT traversal or guide players regarding port forwarding.

---

## Connect to Game Server (Join Multiplayer Session)

* **Use case title**: Connect to Game Server (Join Multiplayer Session)
* **Iteration**: 1
* **Primary Actor**: Joining Player
* **Goal in context**: The player wants to join a multiplayer game session hosted by another player.
* **Preconditions**:
  - The player is logged into their profile.
  - The player has the host's IP address and port number.
* **Trigger**: The player selects "Join Game" from the multiplayer menu.
* **Scenario**:
  1. The player clicks on "Join Game."
  2. The system prompts for the host's IP address and port number.
  3. The player enters the required information.
  4. The system attempts to connect to the host's game server.
  5. Upon successful connection, the client and server exchange initial data.
  6. The player joins the game lobby or session.
* **Post conditions**:
  - The player is connected to the host's game server.
  - The player can participate in the multiplayer game.
* **Exceptions**:
  1. **Connection Refused or Timed Out**:
     - The system notifies the player that a connection could not be established.
  2. **Incorrect IP or Port**:
     - The system prompts the player to check and re-enter the connection details.
  3. **Server Full**:
     - If the server has reached its maximum capacity, the system informs the player.
* **Priority**: High
* **When available**: Version 1.0 (Initial Release)
* **Frequency of use**: High
* **Channel to actor**: Game application GUI
* **Secondary actors**: Host Player
* **Channel to secondary actors**: Network sockets
* **Open issues**:
  - Implement retry mechanisms for unstable networks.
  - Handle synchronization of game states upon joining.

---

## Update Profile Game Statistics

* **Use case title**: Update Profile Game Statistics
* **Iteration**: 1
* **Primary Actor**: Player
* **Goal in context**: After completing a game, the player's profile statistics are updated to reflect their performance.
* **Preconditions**:
  - The player has just finished a game session (win, loss, draw).
* **Trigger**: The game session ends, triggering the update of statistics.
* **Scenario**:
  1. The game determines the outcome for the player (win, loss, draw).
  2. The system retrieves the player's game statistics for the specific game.
  3. The system updates relevant statistics:
     - Increments the total games played.
     - Increments wins, losses, or draws based on the outcome.
     - Recalculates the win rate.
     - Updates average moves per game and best win streak if applicable.
  4. The system saves the updated statistics back to the profile.
  5. The system notifies the player of their updated statistics.
* **Post conditions**:
  - The player's game statistics are updated to include the latest game.
* **Exceptions**:
  1. **Save Failure**:
     - If the system cannot save statistics (e.g., due to disk error), it warns the player and logs the error.
  2. **Data Corruption**:
     - If data becomes corrupt during the update, the system attempts to restore from a backup or alerts the player.
* **Priority**: Medium
* **When available**: Version 1.0 (Initial Release)
* **Frequency of use**: After each game session
* **Channel to actor**: Game application GUI
* **Secondary actors**: None
* **Channel to secondary actors**: N/A
* **Open issues**:
  - Implement backups or transaction logs for profile data.
  - Ensure thread-safe updates if multiple games can affect the profile simultaneously.

---

## Manage Friends List

* **Use case title**: Manage Friends List
* **Iteration**: 2
* **Primary Actor**: Player
* **Goal in context**: The player wants to manage a list of friends to easily connect and play with them.
* **Preconditions**:
  - The player is logged into their profile.
* **Trigger**: The player selects the "Friends" option from the main menu.
* **Scenario**:
  1. The player navigates to the "Friends" section.
  2. The system displays the player's current friends list.
  3. The player chooses to:
     - Add a new friend by username.
     - Remove an existing friend.
     - View friend profiles.
  4. **Adding a Friend**:
     - The player enters the friend's username.
     - The system adds the username to the friends list if not already present.
     - *(Future enhancement: Verify the friend's existence and send a request.)*
  5. The system saves the updated friends list.
* **Post conditions**:
  - The player's friends list is updated accordingly.
* **Exceptions**:
  1. **Duplicate Friend**:
     - If the username is already in the friends list, the system notifies the player.
  2. **Invalid Username**:
     - If the entered username is invalid or empty, the system prompts for correction.
* **Priority**: Low
* **When available**: Version 1.1 or later (Planned Feature)
* **Frequency of use**: Variable
* **Channel to actor**: Game application GUI
* **Secondary actors**: None (as profiles are local)
* **Channel to secondary actors**: N/A
* **Open issues**:
  - Decide how to handle friend verification across local profiles.
  - Consider implementing a networked friend request system.

---

## Edit Profile Information

* **Use case title**: Edit Profile Information
* **Iteration**: 1
* **Primary Actor**: Player
* **Goal in context**: The player wants to update their profile details such as name, email, region, or password.
* **Preconditions**:
  - The player is logged into their profile.
* **Trigger**: The player selects the "Edit Profile" option.
* **Scenario**:
  1. The player navigates to "Edit Profile."
  2. The system displays the current profile information.
  3. The player modifies the desired fields.
  4. If changing the password, the system prompts for the current password and the new password.
  5. The system validates the new information:
     - Checks password strength.
     - Verifies email format.
  6. The system updates the profile with the new values.
  7. The system saves the updated profile.
  8. The system confirms the successful update to the player.
* **Post conditions**:
  - The player's profile reflects the updated information.
* **Exceptions**:
  1. **Incorrect Current Password**:
     - If the player provides an incorrect current password when attempting to change it, the system denies the change.
  2. **Validation Failure**:
     - If any new data doesn't meet validation criteria, the system highlights the issues.
* **Priority**: Medium
* **When available**: Version 1.0 (Initial Release)
* **Frequency of use**: Infrequent
* **Channel to actor**: Game application GUI
* **Secondary actors**: None
* **Channel to secondary actors**: N/A
* **Open issues**:
  - Determine if email changes require re-verification (though profiles are local).
  - Decide on logging changes for security purposes.

---

## Disconnect from Game Session

* **Use case title**: Disconnect from Game Session
* **Iteration**: 1
* **Primary Actor**: Player
* **Goal in context**: The player wants to leave a multiplayer game session gracefully.
* **Preconditions**:
  - The player is currently connected to a game session.
* **Trigger**: The player chooses to exit the game or disconnect.
* **Scenario**:
  1. The player selects "Disconnect" or closes the game.
  2. The system sends a disconnect notification to the game server.
  3. The server processes the disconnect and updates the game state accordingly.
  4. The system closes the player's network connection.
  5. The player is returned to the main menu.
* **Post conditions**:
  - The player is no longer part of the game session.
  - Resources are released on both client and server sides.
* **Exceptions**:
  1. **Network Error**:
     - If the disconnect notification cannot be sent, the system closes the connection and notes the irregular disconnect.
  2. **In-Game Penalties**:
     - If the game imposes penalties for quitting early, the system applies them (e.g., counts as a loss).
* **Priority**: High
* **When available**: Version 1.0 (Initial Release)
* **Frequency of use**: Variable
* **Channel to actor**: Game application GUI
* **Secondary actors**: Host Player
* **Channel to secondary actors**: Network sockets
* **Open issues**:
  - Decide on penalties for abrupt disconnections.
  - Implement notifications to other players about the player's departure.

---

## Handle Connection Loss and Reconnection

* **Use case title**: Handle Connection Loss and Reconnection
* **Iteration**: 1
* **Primary Actor**: Player
* **Goal in context**: The system needs to manage unexpected network interruptions and attempt reconnections.
* **Preconditions**:
  - The player is connected to a game session.
* **Trigger**: A network interruption occurs, causing loss of connection.
* **Scenario**:
  1. The system detects the loss of connection to the game server.
  2. The system notifies the player of the connection issue.
  3. The system automatically attempts to reconnect to the server.
  4. If reconnection is successful:
     - The system resynchronizes game data with the server.
     - The player continues the game.
  5. If reconnection fails after several attempts:
     - The system informs the player.
     - The player is returned to the main menu.
* **Post conditions**:
  - **Success**: The player resumes the game with minimal disruption.
  - **Failure**: The player is disconnected and must rejoin or start a new session.
* **Exceptions**:
  1. **Host Unavailable**:
     - If the game server is down, reconnection is impossible.
  2. **Unstable Network**:
     - Persistent network issues prevent successful reconnection.
* **Priority**: Medium
* **When available**: Version 1.0 (Initial Release)
* **Frequency of use**: Occasional, depending on network conditions
* **Channel to actor**: Game application GUI
* **Secondary actors**: Host Player
* **Channel to secondary actors**: Network sockets
* **Open issues**:
  - Determine reconnection attempt limits and intervals.
  - Handle game state consistency during reconnections.

---

## View Game Statistics

* **Use case title**: View Game Statistics
* **Iteration**: 1
* **Primary Actor**: Player
* **Goal in context**: The player wants to view their game statistics to monitor their performance.
* **Preconditions**:
  - The player is logged into their profile.
* **Trigger**: The player selects "View Statistics" from the profile menu.
* **Scenario**:
  1. The player navigates to "View Statistics."
  2. The system retrieves the player's game statistics for all games.
  3. The system displays the statistics, such as:
     - Total games played
     - Wins, losses, and draws
     - Win rate
     - Average moves per game
     - Best win streak
  4. The player reviews their performance data.
* **Post conditions**:
  - The player has up-to-date information on their game performance.
* **Exceptions**:
  1. **No Data Available**:
     - If the player hasn't played any games yet, the system informs them that no statistics are available.
* **Priority**: Low
* **When available**: Version 1.0 (Initial Release)
* **Frequency of use**: Variable
* **Channel to actor**: Game application GUI
* **Secondary actors**: None
* **Channel to secondary actors**: N/A
* **Open issues**:
  - Decide if statistics should include visual representations (graphs or charts).
  - Consider adding comparative stats with friends (if the friends feature is implemented).

---
