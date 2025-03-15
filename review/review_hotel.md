The Authentication class is empty, making it unclear how users are verified or if they are even authenticated.
Fix: Add methods like login(username, password), logout(), and verify() or something to authenticate the user.
Also try adding like a backup system to authenticate, like otp or backup questions.

The MatchTimer class manages basic time tracking but does not try to hurry the game up.
Fix: Add autoMoveTimeout() to handle scenarios where a player does not move in time.
Integrate MatchTimer with GameSession so the session can force a turn switch.