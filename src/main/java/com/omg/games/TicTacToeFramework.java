package com.omg.games;

import com.omg.gameframework.GameFramework;
import com.omg.gameframework.GameTimer;
import com.omg.games.components.ChatComponent;
import com.omg.games.components.LeaderboardComponent;
import com.omg.games.components.TicTacToeMovementComponent;
import com.omg.games.components.TicTacToeStateComponent;
import com.omg.games.tictactoe.*;
import com.omg.log.Log;
import com.omg.network.GameClient;

import java.util.List;

public class TicTacToeFramework extends GameFramework {
  private Board board;
  private List<Player> players;
  private Player currentPlayer;
  private TicTacToeMovementComponent movementComponent;
  private TicTacToeStateComponent stateComponent;
  private GameTimer player1Timer;  // Timer for Player 1
  private GameTimer player2Timer;  // Timer for Player 2

  public TicTacToeFramework(GameClient gameClient, List<Player> players, Board board) {
    super(gameClient);
    this.board = board;
    this.players = players;
    this.currentPlayer = players.get(0);
  }

  @Override
  public void initializeGame() {
    // Add Chat Component
    ChatComponent chatComponent = new ChatComponent(this);
    addGameComponent(chatComponent);

    // Add Leaderboard Component
    LeaderboardComponent leaderboardComponent = new LeaderboardComponent(this);
    addGameComponent(leaderboardComponent);

    // Add TicTacToe Move Component
    movementComponent = new TicTacToeMovementComponent(this, board);
    addGameComponent(movementComponent);

    // Add TicTacToe State Component
    stateComponent = new TicTacToeStateComponent(this, board);
    addGameComponent(stateComponent);

    // Initialize and start the timers for both players (5 minutes each)
    player1Timer = new GameTimer(300); // 300 seconds = 5 minutes
    player2Timer = new GameTimer(300); // 300 seconds = 5 minutes

    // Start player 1's timer
    player1Timer.start(this::onPlayer1Timeout);
    Log.info("Game initialized. " + getCurrentPlayer().getName() + "'s turn (" +
             getCurrentPlayer().getMarker() + ")");
  }

  // Timeout callback for player 1
  public void onPlayer1Timeout() {
    Log.info("Player 1's time has expired! Player 2 wins.");
    // Set the game state to TIMEOUT, with Player 2 as the winner
    stateComponent.setTimeoutState();  // Mark the game as timed out
    stateComponent.updateScore();  // Update the score based on the timeout


    // update UI to inform state
  }

  // Timeout callback for player 2
  public void onPlayer2Timeout() {
    Log.info("Player 2's time has expired! Player 1 wins.");
    // Set the game state to TIMEOUT, with Player 1 as the winner
    stateComponent.setTimeoutState();  // Mark the game as timed out
    stateComponent.updateScore();  // Update the score based on the timeout


    // update UI to inform state
  }

  public boolean handlePlayerMove(int row, int col) {
    if (getGameState() != GameState.IN_PROGRESS) {
      return false;
    }

    Move move = new Move(row, col, getCurrentPlayer().getMarker());

    if (movementComponent.isValidMove(move)) {
      boolean moveSuccessful = movementComponent.handleMove(getCurrentPlayer(), move);

      if (moveSuccessful) {
        // Check game state after move using the state component
        GameState updatedState = stateComponent.checkGameState(getCurrentPlayer());

        // Switch player if game is still in progress
        if (updatedState == GameState.IN_PROGRESS) {
          switchPlayer();
        }

        return true;
      }
    }

    return false;
  }

  public void switchPlayer() {
    // Stop the current player's timer
    if (currentPlayer == players.get(0)) {
      player1Timer.stop();
      player2Timer.start(this::onPlayer2Timeout);  // Start Player 2's timer
    } else {
      player2Timer.stop();
      player1Timer.start(this::onPlayer1Timeout);  // Start Player 1's timer
    }

    currentPlayer = (currentPlayer == players.get(0)) ? players.get(1) : players.get(0);
    Log.info(getCurrentPlayer().getName() + "'s turn (" + getCurrentPlayer().getMarker() + ")");
  }

  public void resetGame() {
    // Reset board
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        board.getCell(i, j).setMarker(Marker.EMPTY);
      }
    }

    // Reset state using the state component
    stateComponent.resetGameState();

    // Reset to first player
    currentPlayer = players.get(0);

    // Reset the timers
    player1Timer.reset();
    player2Timer.reset();

    // Start player 1's timer
    player1Timer.start(this::onPlayer1Timeout);

    Log.info("Game reset. " + getCurrentPlayer().getName() + "'s turn (" +
             getCurrentPlayer().getMarker() + ")");
  }

  public Player getCurrentPlayer() {
    return currentPlayer;
  }

  public GameState getGameState() {
    return stateComponent.getCurrentState();
  }

  public Board getBoard() {
    return board;
  }


  public GameTimer getPlayer1Timer() {
    return player1Timer;
  }

  public GameTimer getPlayer2Timer() {
    return player2Timer;
  }

  public TicTacToeStateComponent getStateComponent() {
    return stateComponent;
  }
}
