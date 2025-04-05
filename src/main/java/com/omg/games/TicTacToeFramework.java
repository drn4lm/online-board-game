package com.omg.games;

import com.omg.gameframework.GameFramework;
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

    // Initial state log
    Log.info("Game initialized. " + getCurrentPlayer().getName() + "'s turn (" +
             getCurrentPlayer().getMarker() + ")");
  }

  /**
   * Handles a player's move at the specified position
   * @param row Row position
   * @param col Column position
   * @return true if the move was successful, false otherwise
   */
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

  /**
   * Switches the current player
   */
  public void switchPlayer() {
    currentPlayer = (currentPlayer == players.get(0)) ? players.get(1) : players.get(0);
    Log.info(getCurrentPlayer().getName() + "'s turn (" + getCurrentPlayer().getMarker() + ")");
  }

  /**
   * Resets the game to its initial state
   */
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

    Log.info("Game reset. " + getCurrentPlayer().getName() + "'s turn (" +
             getCurrentPlayer().getMarker() + ")");
  }

  /**
   * Gets the current player
   * @return The current player
   */
  public Player getCurrentPlayer() {
    return currentPlayer;
  }

  /**
   * Gets the current game state
   * @return The current game state
   */
  public GameState getGameState() {
    return stateComponent.getCurrentState();
  }

  /**
   * Gets the game board
   * @return The game board
   */
  public Board getBoard() {
    return board;
  }
}