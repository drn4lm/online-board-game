package com.omg.games;

import com.omg.gameframework.GameFramework;
import com.omg.games.components.ChatComponent;
import com.omg.games.components.LeaderboardComponent;
import com.omg.games.components.TicTacToeMovementComponent;
import com.omg.network.GameClient;

/*
 * @version 1.0.0
 */
public class TicTacToeFramework extends GameFramework
{
  public TicTacToeFramework(GameClient gameClient)
  {
    super(gameClient);
  }

  @Override
  public void initializeGame()
  {
    // Add Chat Component.
    {
      ChatComponent chatComponent = new ChatComponent(this);

      addGameComponent(chatComponent);
    }

    // Add Leaderboard Component.
    {
      LeaderboardComponent leaderboardComponent = new LeaderboardComponent(this);

      addGameComponent(leaderboardComponent);
    }

    // Add Tic Tac Toe Component.
    {
      TicTacToeMovementComponent ticTacToeMovementComponent = new TicTacToeMovementComponent(this);

      addGameComponent(ticTacToeMovementComponent);
    }
  }
}
