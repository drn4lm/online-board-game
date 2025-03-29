package com.omg.games.components;

import com.omg.gameframework.AbstractGameComponent;

/*
 * @version 1.0.0
 */


import com.omg.games.tictactoe.Board;
import com.omg.games.tictactoe.Move;
import com.omg.games.tictactoe.Player;

public class TicTacToeMovementComponent extends AbstractGameComponent {

  private Board board;

  public TicTacToeMovementComponent(Board board) {
    this.board = board;
  }

  public boolean handleMove(Player player) {
    Move move = player.makeMove();
    if (isValidMove(move)) {
      board.markCell(move);
      return true;
    }
    return false;
  }


  public boolean isValidMove(Move move) {
    int row = move.getRow();
    int col = move.getCol();

    if (row < 0 || row >= 3 || col < 0 || col >= 3) {
      return false;
    }

    return board.getCell(row, col).isEmpty();
  }

}

