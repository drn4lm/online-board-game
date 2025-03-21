# **Leaderboard Class Diagram Review**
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
2. **Order and Criteria**
    - Having these as distinct functions allows for many different sorting strategies to be used and easily implemented.

## **Feature Proposal**
1. **Ability to Sort Leaderboard by Game**
   - Have a filter option in your Leaderboard class that allows the user to pick which game's leaderboard they want to use. This is a better idea than merging all the games into one big leaderboard
2. **Add Option To See Personal Stats**
   - Implement the leaderboard class such that the player's own personal ranking is highlighted in some way. When viewing the leaderboard during a match, you might also want to highlight the opponents ranking as well. The GUI team could do this by using distinct colours (blue for player and red for opponent).