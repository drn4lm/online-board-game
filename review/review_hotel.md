## Networking Use Case Diagram 

## Strengths

- The daigram covers a  broad range of functionalities like Chat, SpectatorMode and CreateGameSession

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

