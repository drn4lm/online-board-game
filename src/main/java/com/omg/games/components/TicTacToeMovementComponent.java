package com.omg.games.components;

import com.omg.gameframework.AbstractGameComponent;
import com.omg.gameframework.GameFramework;
import com.omg.games.tictactoe.Board;
import com.omg.games.tictactoe.Move;
import com.omg.games.tictactoe.Player;

/*
 * @version 1.0.0
 */
public class TicTacToeMovementComponent extends AbstractGameComponent
{
  private Board m_Board;

  public TicTacToeMovementComponent(GameFramework gameFramework, Board board)
  {
    super(gameFramework);

    m_Board = board;

    setUpdateRateMilliseconds(512); // Update every 512 ms (this rate may be adjusted)
  }

  @Override
  public void update()
  {
    // Future updates can be handled here
  }

  // Handle the move made by the player
  public boolean handleMove(Player player)
  {
    Move move = player.makeMove();
    if (isValidMove(move))
    {
      m_Board.markCell(move);  // Mark the move on the board
      return true;  // Move was successful
    }
    return false;  // Invalid move
  }

  // Validate if the move is within bounds and the cell is empty
  public boolean isValidMove(Move move)
  {
    int iRow    = move.getRow();
    int iColumn = move.getCol();

    if (iRow < 0 || iRow >= 3 || iColumn < 0 || iColumn >= 3)  // Check if within board bounds
    {
      return false;
    }

    return m_Board.getCell(iRow, iColumn).isEmpty();  // Check if the cell is empty
  }
}
