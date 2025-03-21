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