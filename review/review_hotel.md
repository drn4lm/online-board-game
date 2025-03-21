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
---