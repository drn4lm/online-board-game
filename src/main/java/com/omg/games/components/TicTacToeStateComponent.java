package com.omg.games.components;

import com.omg.gameframework.AbstractGameComponent;
import com.omg.gameframework.GameFramework;
import com.omg.games.TicTacToeFramework;
import com.omg.games.tictactoe.Board;
import com.omg.games.tictactoe.GameState;
import com.omg.games.tictactoe.Marker;
import com.omg.games.tictactoe.Player;
import com.omg.log.Log;

/**
 * Component responsible for managing game state in the Tic Tac Toe game
 * @version 1.0.0
 */
public class TicTacToeStateComponent extends AbstractGameComponent {
  private Board board;
  private int scoreX = 0;
  private int scoreO = 0;
  private GameState currentState;

  public TicTacToeStateComponent(GameFramework gameFramework, Board board) {
    super(gameFramework);
    this.board = board;
    this.currentState = GameState.IN_PROGRESS;
    setUpdateRateMilliseconds(512);
  }

  @Override
  public void update() {
    // Optional periodic checks if needed
  }

  /**
   * Checks the game state after a player's move
   * @param currentPlayer The player who just made a move
   * @return The updated game state
   */
  public GameState checkGameState(Player currentPlayer) {
    if (board.checkWin(currentPlayer.getMarker())) {
      currentState = (currentPlayer.getMarker() == Marker.X) ? GameState.X_WINS : GameState.O_WINS;
      updateScore();
      Log.info("Player " + currentPlayer.getName() + " wins!");
    } else if (board.isFull()) {
      currentState = GameState.DRAW;
      Log.info("Game is a draw!");
    }

    return currentState;
  }

  /**
   * Updates the score based on the current game state
   */
  public void updateScore() {
    if (currentState == GameState.X_WINS) {
      scoreX++;
    } else if (currentState == GameState.O_WINS) {
      scoreO++;
    }
  }

  /**
   * Resets the game state to IN_PROGRESS
   */
  public void resetGameState() {
    currentState = GameState.IN_PROGRESS;
  }

  /**
   * Resets the scores to zero
   */
  public void resetScores() {
    scoreX = 0;
    scoreO = 0;
  }

  /**
   * Gets the current state of the game
   * @return The current game state
   */
  public GameState getCurrentState() {
    return currentState;
  }

  /**
   * Gets the X player's score
   * @return The score for player X
   */
  public int getScoreX() {
    return scoreX;
  }

  /**
   * Gets the O player's score
   * @return The score for player O
   */
  public int getScoreO() {
    return scoreO;
  }

  public void setTimeoutState()
  {

    this.currentState = GameState.TIMEOUT;
  }
}