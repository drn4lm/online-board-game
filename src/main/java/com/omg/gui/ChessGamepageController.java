package com.omg.gui;

import com.omg.gameframework.GameFramework;
import com.omg.games.chess.GameStatus;
import com.omg.games.components.ChatComponent;
import com.omg.games.components.ChessMoveComponent;
import com.omg.games.components.LeaderboardComponent;
import com.omg.network.GameClient;
import com.omg.network.TransmitMode;
import java.util.Map;

public class ChessFramework extends GameFramework
{
  public ChessFramework(GameClient gameClient)
  {
    super(gameClient);
  }

  @Override
  public void initializeGame()
  {
    // Add Chat Component
    ChatComponent chatComponent = new ChatComponent(this);
    addGameComponent(chatComponent);

    // Add Leaderboard Component
    LeaderboardComponent leaderboardComponent = new LeaderboardComponent(this);
    addGameComponent(leaderboardComponent);

    // Add Chess Move Component
    ChessMoveComponent chessMoveComponent = new ChessMoveComponent(this);
    addGameComponent(chessMoveComponent);
  }

  // Start the game and send the CHESS_START message to the server
  public void startGame() {
    if (getGameClient() != null) {
      // Prepare the message to send to the server
      String message = "Starting the Chess game!";

      // Send CHESS_START tag to the server
      getGameClient().sendMessageToServer(Map.of("message", message), TransmitMode.RELIABLE);

      System.out.println("Game started!");
    } else {
      System.out.println("GameClient is not initialized.");
    }
  }



}
