The Authentication class is empty, making it unclear how users are verified or if they are even authenticated.
Fix: Add methods like login(username, password), logout(), and verify() or something to authenticate the user.
Also try adding like a backup system to authenticate, like otp or backup questions.

The MatchTimer class manages basic time tracking but does not try to hurry the game up.
Fix: Add autoMoveTimeout() to handle scenarios where a player does not move in time.
Integrate MatchTimer with GameSession so the session can force a turn switch.
* too small to be seen
- all the classes are way too small to be seen. You have to get a microscope to look at the things.
- The way anyone could fix this is by making different files for different parts, so game logic has different file and etc.

*****  Authentication Feedback *****
Authentication class is empty meaning that there is no way to authenticate anything? There should be a method to authenticate moves or the player logging in.

No authentication methods are defined, meaning user validation is missing.
(Server: createGameSession()) – No user validation before creating a game session. It could validate the person by either sending a otp ( one time password) or do it with the backup codes. In addition to that, they could use security queestions as well.

The system doesn’t check if the user is authenticated before allowing them to start a game.They could fix this with the things i mentioned above.

* (Authentication box missing session/token management) – No session management implementation
- The system lacks details on how user sessions are stored and managed. They should have a way where player could see his stores sessions.

* (GameSession: addPlayer()) – No authorization control
- There should be like a method checking if this player is suppose to match with him/ if he is the right person to play with another person.

* (MatchTimer: startTimer()) – No protection against starting the timer.
- Players may be able to start the timers at any given time. There should be like a way in which both players need to agree before starting the timer.

* ChatManager class has no security – No chat filtering
  The chat could be used for spam/ abuse or could be a way to harass other people.


* (Server: activeSessions List<GameSession>) – Ensure proper session cleanup
- Automatically remove inactive sessions from memory or remove the last couple of sessions after playing x sessions.

****** Authentication  Improvements *****

Add login, registration, and session/token management methods.
* (Server: createGameSession()) – Check if a player is logged in before allowing session creation.
- Authenticate it by making a player click something.
- Only authenticated users should be able to start new games.

* (GameSession: addPlayer()) – Ensure only invited players can join a game

* (MatchTimer: startTimer()) – Server-side enforcement of timer rules
- Ensure players cannot modify timers client-side. Only the developers can modify the timer. Before starting the timer, both players should agree to it.

* (ChatManager class) – Implement chat moderation tools
- Add filters to prevent inappropriate messages.

