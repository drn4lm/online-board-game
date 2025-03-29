package com.omg.games;

import com.omg.gameframework.GameFramework;
import com.omg.games.components.ChatComponent;
import com.omg.games.components.LeaderboardComponent;
import com.omg.games.components.TicTacToeMovementComponent;
import com.omg.games.tictactoe.Board;
import com.omg.games.tictactoe.GameState;
import com.omg.games.tictactoe.Marker;
import com.omg.games.tictactoe.Move;
import com.omg.games.tictactoe.Player;
import com.omg.network.GameClient;

import com.omg.games.tictactoe.Game;

import java.util.List;

/*
 * @version 1.0.0
 */
public class TicTacToeFramework extends GameFramework
{
  private Board board;

  private List<Player> players;

  private Player currentPlayer;

  private GameState state;

  private TicTacToeMovementComponent movementComponent;

  public TicTacToeFramework(GameClient gameClient)
  {
    super(gameClient);

    this.board = board;

    this.players = players;

    this.currentPlayer = players.get(0);

    this.state = GameState.IN_PROGRESS;
  }

  @Override
  public void initializeGame()
  {
    // Add Chat Component.
    {
      ChatComponent chatComponent = new ChatComponent();

      addGameComponent(chatComponent);
    }

    // Add Leaderboard Component.
    {
      LeaderboardComponent leaderboardComponent = new LeaderboardComponent();

      addGameComponent(leaderboardComponent);
    }

    // Add TicTacToe Move Component.
    {
      TicTacToeMovementComponent ticTacToeMovementComponent = new TicTacToeMovementComponent(board);

      addGameComponent(ticTacToeMovementComponent);
    }
  }
  private void switchPlayer() {
    currentPlayer = (currentPlayer == players.get(0)) ? players.get(1) : players.get(0);
  }

  public void start() {
    while (state == GameState.IN_PROGRESS) {
      board.display();
      System.out.println(currentPlayer.getName() + "'s turn (" + currentPlayer.getMarker() + ")");
      boolean moveMade = false;
      while (!moveMade) {
        Move move = currentPlayer.makeMove();
        moveMade = board.markCell(move);
        if (!moveMade) {
          System.out.println("Cell already taken. Try again.");
        }
      }

      if (board.checkWin(currentPlayer.getMarker())) {
        board.display();
        state = currentPlayer.getMarker() == Marker.X ? GameState.X_WINS : GameState.O_WINS;
        System.out.println("Player " + currentPlayer.getName() + " wins!");
      } else if (board.isFull()) {
        board.display();
        state = GameState.DRAW;
        System.out.println("Game is a draw!");
      } else {
        switchPlayer();
      }
    }
  }
}
