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
