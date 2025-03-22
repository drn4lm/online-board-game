-----

# 1. Some minor fixes required with consistency & naming conventions:

- Ensure class names, attributes, and methods follow a consistent naming style (GetUserID() uses PascalCase while get_username() uses snake_case.) .


# 2. Ensuring Skill-Based Matchmaking (SBMM) is Applied in Matchmaker

## Summary  
Right now, the game **tracks MMR (Matchmaking Rating)** through the `skillBasedMatchMaking` class, which calculates rankings based on wins, losses, and levels for different games like Tic-Tac-Toe, Checkers, and CF. But while `matchMaker` handles **player queueing and match creation**, it doesn’t seem to **actually use MMR when picking opponents**.  

This means players might be **matched randomly instead of based on skill**, which isn't great for fairness. We need to make sure **MMR is actually being used when matchmaking**, so players get fairer games.

## Why This is Needed  
- The **`skillBasedMatchMaking` class** calculates MMR, but the **`matchMaker` class doesn’t seem to use it** when making matches.  
- **`findOpponents()` in `matchMaker`** probably just picks whoever’s available, not who’s at a similar skill level.  
- The **`JoinGame` and `CreateGameSession` use cases** don’t mention MMR filtering, so matchmaking might still be totally random.  
- **`matchMaker` should pull MMR from `skillBasedMatchMaking` before assigning opponents.**  
- **`GameSession` should enforce MMR brackets, so players aren’t placed in unfair matchups.**    

## How To Fix?
### **Actually Use MMR in Matchmaking:**  
- Update **`matchMaker`** so `findOpponents()` picks players **within a similar MMR range** instead of just whoever’s available.  
- Modify **MatchmakingSystem** to **filter players based on MMR before queuing them into matches**.  
- Make sure **JoinGame & CreateGameSession** check a player's **MMR** before letting them join.  
- Add **ranked and casual modes**:
  - **Ranked Mode:** Matches are based strictly on MMR.  
  - **Casual Mode:** Open matchmaking with fewer restrictions.  

### **What Else Needs to Change?**  
- **Make sure `matchMaker` actually retrieves MMR** from `skillBasedMatchMaking`.  
- **Modify `GameSession` to enforce MMR rules**, so players aren’t matched unfairly.  
- **Update the lobby UI** so players can see their **estimated MMR range** before finding a match.  

### **(Optional) Match by Region Too**  
- Add a `region` attribute in **Player class** so matchmaking can **prioritize lower-ping opponents**.  

## Where This Fits In  
- **Use Cases:** `skillBasedMatchMaking`, `CreateGameSession`, `JoinGame`, `matchMaker.findOpponents()` (**these need to actively use MMR**).  
- **Class Diagram Updates:**  
  - Make sure `matchMaker` **actually considers MMR** in `findOpponents()`.  
  - Update `MatchmakingSystem` so it **retrieves MMR from `skillBasedMatchMaking`** before assigning matches.  
  - Ensure `GameSession` enforces **MMR restrictions** for ranked play.  

## How This Helps  
- **Fairer matches and no more huge skill gaps**, keeping new players from getting stomped, increasing player retention.  

-----

### Hotel Use Case Description Review

## The good
- Channels to actors and secondary actors are are logical and consistent
- Scenario descriptions are preicse and easy to follow
- Proof of modification is indicated via iteration counts
- Many of the descriptions are written in great detail
- Lots of game functionality is covered
- Use case description format is consistent throughout the document
- Document is well formatted for easy navigation

## Things to improve on
- Better communication between subteams could be beneficial because I am seeing many repeated use case descriptions
- While the descriptions follow the general format, things like font size and colour should be consistent
- Many of the descriptions have specified open issues, but many of them do not have solutions to these issues
- Most of the descriptions are still on iteration 1, updating these iteration counts could account for the unresolved open issues

### Hotel Leaderboard Use Case Description Review (pg.51-52)

## The good
- The general format of the descriptions are consistent with what I have
- Channels to actors are spot on
- Scenario descriptions are very informative

## Things to improve on
- I would change priority on both descriptions to medium-high since the leaderboard is crucial to insuring the competitiveness of players - competitiveness is incentive to play 
- I would change the preconditions because players should be allowed to check the leaderboard and stats whenever they please, not just at the main menu
- Open issues could have been easily resolved had you updated the iteration counts

## Feature proposal
- Implement different leaderboards for the different games (chess, connect-4, etc.) because some people might want to see their stats in a specific game
- Add more descriptions for stats (ie. If a player wants to check their win/loss ratio in the last 5 games)

-----

The Authentication class is empty, making it unclear how users are verified or if they are even authenticated.
Fix: Add methods like login(username, password), logout(), and verify() or something to authenticate the user.
Also try adding like a backup system to authenticate, like otp or backup questions.

The MatchTimer class manages basic time tracking but does not try to hurry the game up.
Fix: Add autoMoveTimeout() to handle scenarios where a player does not move in time.
Integrate MatchTimer with GameSession so the session can force a turn switch.

* too small to be seen
- all the classes are way too small to be seen. You have to get a microscope to look at the things. 
- The way anyone could fix this is by making different files for different parts, so game logic has different file and etc.

* Game Logic Mistakes

* (CheckersGame & TicTacToeGame classes) – No player authentication inside game logic,
Right now, the games don’t seem to validate whether a move request is coming from an authenticated player or not.
- 
* (CheckersBoard & TicTacToeBoard) – Lack of game state persistence
  - If the player disconnects or leaves, there’s no method to save the game progress. 
  - There should be a method implemented, so if a player does disconnects or if the server does crashes, the game saves it progress for a couple of minutes, if the player doesnt return, the other player wins.

* (CheckersGame: changeTurn() method) – Validating the turn is missing
  - The diagram does not have any methods ensuring that the piece the player is playing is valid or not. For example, a player could play king in a straight line but that is not valid.

* (TicTacToeGame: AIMove array) – AI logic is unclear
  - No details are provided about how the AI makes decisions, this might not be a good idea.
  
* (CheckersBoard: validateMove() method) – anti cheat
  - The system does not specify how moves are validated to prevent players from making invalid moves. Or does not prevent a player from cheating.

* (GameSession: processMove()) – No concurrency handling
- If multiple players send moves at the same time, there is no indication that the conditions are handled.

* (Server: activeSessions List<GameSession>) – Too many servers might be risky.
- If sessions are not properly cleaned up, the server may run out of memory. Delete the servers that are too old so we can free up some memory.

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


***** Game Logic Improvements *****

* (CheckersGame & TicTacToeGame) – Require authentication for move requests
- Ensure only authenticated users can send game moves. So for example, we don't want user 1 to make moves for user 2. It needs to authenticate in a way that the correct person is making the right move.

* (CheckersBoard & TicTacToeBoard) – Implement game state storage
* Use a database or file system to save game progress and resume if the person disconnects.

* (TicTacToeGame: AIMove array) – Improve AI logic
- Use  Monte Carlo methods to make AI more challenging.
- The Monte Carlo definition below is from *GOOGLE*.
- A Monte Carlo simulation is a way to model the probability of different outcomes in a process that cannot easily be predicted due to the intervention of random

* (CheckersBoard: validateMove()) – Server-side move validation
- Ensure all moves are validated in the  server-side before applying them.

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

-----

## Networking Use Case Diagram 

## Strengths

- The diagram covers a  broad range of functionalities like Chat, SpectatorMode and CreateGameSession

## Weaknesses and Sugegestions

-  Unnecessary or Vague Use Cases : SkillBasedMatchMaking & Friends
    - These use cases aren’t connected to any actors and seem out of place in a networking-focused use case diagram.
    - **Suggestion :** These could be removed and used in the matchmaking/leaderboard session to reduce unnecessary cluttering 

- Incorrect Actor Separation: Server vs. GameSession : 
    - Server and games sessions are shown as seperate actors ,but they could actually be combined into one. The seperation seems unnecessary.
    - **Suggestion :** Merge the two actors into a single  Server 
  
- Incorrect Flow: Send/ReceiveGameMove and ProcessMove :
    - Both of these use cases are connected directly to the client and GameSession, skipping the Server.
    - In a multiplayer game moves are first sent to the Server which then directs to the  GameSession.
    - Typically a seperate game session actor isnt required , but if it is to be included , the flow for these us cases must be corrected 

- Wrong use of Includes :
    - LeaveGameSession includes CompleteGameSession
    - This implies leaving a session always results in completing it .But, if a player disconnects mid game , the game shouldn't end for others 
    - **Suggestion :** Replace it with "extends"

## Constructive Feedback (Design)

- The diagram could be more spaciously designed to improve readability.

-----

# **Hotel Review**
## **Opportunities for improvement**

1. **Simplifying Leaderboard** 
    - The creation of a separate SortCriteria class seems needlessly complicated when you already have a Leaderboard Sorter class. Setting a sorting strategy within the sorter class is a good way of simplifying things.
2. **Removing Redundancies**
    - There is a separate LeaderboardSystem class associated with MatchmakingSystem at the bottom of the diagram. This also seems redundant and could cause confusion during implementation.
3. **Handling Different Games**
    - There does not seem to be clear distinction for how the leaderboard treats different games. You should decide whether to aggregate user scores from all three games or have a separate leaderboard for the three games.
4. **Association Arrows**
    - The diagram only makes use of basic association arrows. Using other relationships like inheritance and dependency can make it more clear how the system will function.
5. **`updateScore`**
    - It would make more sense for this function to be in the LeaderboardUpdater class rather than the Leaderboard class.

## **Elements Done Well**
1. **Adding Relationship to GUI**
    - Having a dependency with the GUI makes it obvious how the system is going to display data
2. **Order and Criteria In Leaderboard**
    - Having these as distinct functions allows for many different sorting strategies to be used and easily implemented.

## **Feature Proposal**
1. **Ability to Sort Leaderboard by Game**
   - Have a filter option in your Leaderboard class that allows the user to pick which game's leaderboard they want to use. This is a better idea than merging all the games into one big leaderboard
2. **Add Option To See Personal Stats**
   - Implement the leaderboard class such that the player's own personal ranking is highlighted in some way. When viewing the leaderboard during a match, you might also want to highlight the opponents ranking as well. The GUI team could do this by using distinct colours (blue for player and red for opponent).

## **Planning Document Review** 
1. **Integration With GUI**
   - A key risk for every team in this group is being able to integrate functionality with the GUI in time. The leaderboard team will be a creating a GUI sketch in their Phase One. Other teams should be doing the same.
2. **Communication During Integration**
   - Integration requires communication between different teams. The planning document should note down the times or dates when members from different teams are able to meet. This is especially true of the GUI team.  

## **Grade Letter Proposal**
### Proposed Grade: A-
### Justification
1. Use case descriptions and diagrams were thorough, detailed, and accounted for many edge cases.
2. The planning document is very consistent with milestones and deadlines. All teams will be working at relatively the same pace. The general plan of deployment is reasonable and their timeline is realistic.
3. Individual classes within the diagram were very well-made. Some small changes could be made to add clarity to some of the smaller details but the overall design patterns were mostly consistent.  
4. One issue with the class diagrams  was that lack of different relationship arrows being used. Association arrows were mainly used. It would have been better if they used other arrows to highlight dependencies or inheritance.

-----

# Hotel Leaderboard Use Case Diagram Review

## Things done well
- The diagram they made was very clear and concise. Everything is easy to find and understandable when taking a look at it. It wasn't too cluttered and it has proper use of extend and includes arrows so I can tell how their class is structured.
- It also covers their use case descriptions well. As I was looking through them I can tell that every description was addressed in some way on their diagram.
- I like that they have both player and game system actors on there. It shows how the system will be involved in the Leaderboard interactions and not just the player.

## Things to improve / feature proposal
- There needs to be inclusion on the actual games chosen, as they have different things to display based on each game. If they're using chess it needs to display ELO, and other games use W/L ratio instead.
- Whilst the structure of the diagram is fine, the actual methods are too vague. A way that it can be more descriptive is by expanding upon the methods like filter and search, showing methods that are used to help these functions or ones that extend them.
- Some of the titles of the methods are too vague. For example, it should be explained how the game system "interacts with Leaderboard" either by using a more specific title or using includers that show how it interacts with the leaderboard.

-----

#Hotel Use Case Diagram Review

Things that were done very well:
1. The exception handling was handled very well
2. Everything is easy to follow and navigate
3. Is it easy to understand the contents of the use cases. 
4. The use cases are written in great detail and provide more than 1 sentence answers
5. Follows the correct template of use cases like trigger, scenario... 
6. Provides it as low priority since is for aesthetic

Things to improve on:
1. For the specifc "Setting an Account Profile Picture" use case, you might want to add a image converter should be there one? (e.g., WebP, GIF)
2. Should there be a default profile picture for a user who does not add one? 

Feedback for Use case for "Setting Up 2FA on Your Account"

Pros:
1. The use case is well structured and has distinct goals, preconditions and ways to manoeuvre.
2. I liked that they had a step by step breakdwon of the actions that a user should take, and what happens at each stage
like when they enter a passwor, then receiving the code, etc.
3. Good error handlings messages
4. Good explanation for preconditions and trigger. 

Cons:
1. It does not address the problem if a user logs in from multiple devices. Maybe they could ass a step or feature that allows a user
to have many devices.
2. I think it would be a good idea to have another seconday confirmation step, to ensure user intentionally enabled the two-factor 
3. What about for non-English speakers who want to access this. Could add options for supports multiple languages. 

-----

# **Matchmaking Class Diagram Review**

## **General Diagram Feedback**

1. **Poor use of relationship arrows:**
  - Most, if not all, of the classes are only linked to each other via the association arrow.
  - Using other arrows could make the relationships between classes clearer.

2. **Mostly good syntax and semantics:**
  - The diagram is mostly correct and consistent in its use of syntax and semantics.
  - Naming conventions and UML conventions are kept consistent.

3. **Some inconsistencies:**
  - Some arrows are annotated and commented, while others aren't.
  - All of these should be kept consistent.

4. **Missing arrows:**
  - Some classes are missing arrows entirely. This makes it unclear what the class is trying to achieve or how it ties in to the rest of the system.

## **Matchmaking Classes Feedback**

### **The Good**

1. **Clear distinction between `matchMaker` and `skillBasedMatchMaking`:**
  - `matchMaker` provides player-accessible matchmaking functions such as queueing for a game.
  - `skillBasedMatchMaking` focuses on the backend logic.

2. **Effective use of an MMR system:**
  - Tracks player ranks by calculating them based on player history. This makes player skill easily comparable.

### **The Bad**

1. **Missing the ability to create private games.**

2. **Poor queue management systems:**
  - While the provided methods and fields allow the players to queue for a game, there is no attribute that stores the queued players.

3. **Redundancy in `skillBasedMatchMaking`:**
  - Multiple win/loss fields for each game type make the diagram messy.
  - Consider using maps and a more centralized ranking system to match players efficiently.

4. **Redundant class structure with `MatchmakingSystem`:**
  - This class seems to have the same use as the matchMaker class discussed earlier.
  - I believe this is a mistake so it is not too important but it should be addressed. 

## **Feature Proposal**
- Implement a private room feature that allows users to create private rooms with passwords so they can host casual games with friends and others.
- Matchmaking rating multipliers. If a user happens to win many games in a row, it's an indicator that perhaps they should be gaining more MMR per win, so adding a system that provides ramping MMR gains is good for fair play.

-----
