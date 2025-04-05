package com.omg.games.components;

import com.omg.gameframework.AbstractGameComponent;
import com.omg.gameframework.GameFramework;
import com.omg.games.TicTacToeFramework;
import com.omg.games.tictactoe.Board;
import com.omg.games.tictactoe.Move;
import com.omg.games.tictactoe.Player;
import com.omg.log.Log;

/**
 * Component responsible for handling movement logic in the Tic Tac Toe game
 */
public class TicTacToeMovementComponent extends AbstractGameComponent {
  private Board board;

  public TicTacToeMovementComponent(GameFramework gameFramework, Board board) {
    super(gameFramework);
    this.board = board;
  }

  @Override
  public void update() {
    // Periodic updates if needed
  }

  /**
   * Checks if a move is valid
   * @param move The move to check
   * @return true if the move is valid, false otherwise
   */
  public boolean isValidMove(Move move) {
    int row = move.getRow();
    int col = move.getCol();

    // Check if coordinates are within bounds
    if (row < 0 || row >= 3 || col < 0 || col >= 3) {
      return false;
    }

    // Check if the cell is empty
    return board.getCell(row, col).isEmpty();
  }

  /**
   * Handles a player's move
   * @param player The player making the move
   * @param move The move to make
   * @return true if the move was successful, false otherwise
   */
  public boolean handleMove(Player player, Move move) {
    if (!isValidMove(move)) {
      return false;
    }

    boolean result = board.markCell(move);
    if (result) {
      Log.info("Player " + player.getName() + " made a move at row " +
               move.getRow() + ", column " + move.getCol());
    }

    return result;
  }

  /**
   * Process a cell click from the UI
   * @param row The row that was clicked
   * @param col The column that was clicked
   * @return true if the move was processed successfully, false otherwise
   */
  public boolean processCellClick(int row, int col) {
    TicTacToeFramework framework = (TicTacToeFramework) getGameFramework();
    return framework.handlePlayerMove(row, col);
  }
}