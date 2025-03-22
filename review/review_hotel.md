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

