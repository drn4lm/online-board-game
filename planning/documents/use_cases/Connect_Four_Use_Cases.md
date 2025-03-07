Connect Four Game Use Cases

Start Game
End Game
Drop Checker
Forfeit

Use Case: Start Game
Primary Actor: Player
Goal in context: Set up the game state such that the game is ready to be played.
Preconditions: A game session is active.
Trigger: Player presses the button to start a game from the connect four main menu.
Scenario:
1. System initializes the game and board.
2. Player sees opponent's name and leaderboard rating.
3. System randomly selects one player to be a black, and one to be white.
4. Player recieves visual confirmation of what colour they are playing.
5. System randomly selects a player to go first.
6. Player recieves visual confirmation of whether they act first or second.
8. Player recieves visual confirmation that the game is starting.
9. System starts the timer of the player who is going first.
Post conditions: The player who is going first has their turn start.
Exceptions:
1. Setup error during game initialization process.
2. Player disconnects during initialization process.
Priority: High – Game cannot function without it.
When available: First iteration.
Frequency of use: Once per game.
Channel to actor: Connect Four game board displayed on a computer screen or monitor.
Secondary actors: Game server that initializes the game.
Channel to secondary actors: API calls and server responses.
Open issues:
1. What happens if a player disconnects during the initialization process?

