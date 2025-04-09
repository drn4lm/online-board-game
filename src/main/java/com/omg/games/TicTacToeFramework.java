package com.omg.games;

import com.omg.gameframework.GameFramework;
import com.omg.games.components.ChatComponent;
import com.omg.games.components.LeaderboardComponent;
import com.omg.games.components.TicTacToeMoveComponent;
import com.omg.network.GameClient;

public class TicTacToeFramework extends GameFramework {

  public TicTacToeFramework(GameClient gameClient) {
    super(gameClient);
  }

  @Override
  public void initializeGame() {
    int ticTacToeTimeLimit = 300; // Time limit for a game of tic-tac-toe in seconds

    // Add Chat Component
    ChatComponent chatComponent = new ChatComponent(this);
    addGameComponent(chatComponent);

    // Add Leaderboard Component
    LeaderboardComponent leaderboardComponent = new LeaderboardComponent(this);
    addGameComponent(leaderboardComponent);

    // Add Tic Tac Toe Move Component.
    TicTacToeMoveComponent ticTacToeMoveComponent = new TicTacToeMoveComponent(this);
    addGameComponent(ticTacToeMoveComponent);

  }



}
