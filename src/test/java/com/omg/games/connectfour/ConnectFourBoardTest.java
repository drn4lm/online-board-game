package com.omg.games.connectfour;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ConnectFourBoardTest
{
  private final ConnectFourBoard connectFourBoard = new ConnectFourBoard();
  private final Cell cell = new Cell();
  private final Checker redChecker = new Checker(Colour.RED);
  private final Checker blackChecker = new Checker(Colour.BLACK);
  private final Cell emptyCell = new Cell();
  private final Cell redCell = new Cell();
  private final Cell blackCell = new Cell();

  @Test
  void testCheckValidColumn()
  {
    int column = 4;
    // Test with column with room
    assertTrue(connectFourBoard.checkValidColumn(column));
    // Fill column
    for(int i = 0; i < 6; i++) {
      cell.setChecker(redChecker);
      connectFourBoard.setCell(i, column, cell);
    }
    // Test with full column
    assertFalse(connectFourBoard.checkValidColumn(column));
  }

  @Test
  void testFindEmptyCellInColumn()
  {
    // Test the return of the lowest empty cell in the column
    assertEquals(connectFourBoard.findEmptyCellInColumn(2),connectFourBoard.getConnectFourBoard()[5][2]);
  }

  @Test
  void testCheckDraw()
  {
    // Check draw with empty board
    assertFalse(connectFourBoard.CheckDraw());
    // Fill column of board
    for(int row = 0; row < 6; row++){
      cell.setChecker(redChecker);
      connectFourBoard.getConnectFourBoard()[row][0] = cell;
    }
    // Check draw with partially filled board
    assertFalse(connectFourBoard.CheckDraw());
    // Fill board with checkers
    for(int row = 0; row < 6; row++){
      for(int column = 1; column < 7; column++){
        cell.setChecker(redChecker);
        connectFourBoard.getConnectFourBoard()[row][column] = cell;
      }
    }
    // Check draw with fully filled board
    assertTrue(connectFourBoard.CheckDraw());
  }

  @Test
  void testCheckWin()
  {

    redCell.setChecker(redChecker);
    blackCell.setChecker(blackChecker);

    // Set up empty board
    Cell[][] board1 = {{emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell}};
    connectFourBoard.setConnectFourBoard(board1);
    // Test if red or black win
    assertFalse(connectFourBoard.CheckWin(Colour.BLACK));
    assertFalse(connectFourBoard.CheckWin(Colour.RED));

    // Set up blocked horizontal win board
    Cell[][] board2 = {{emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {emptyCell,redCell,redCell,redCell,blackCell,blackCell,blackCell},
                       {redCell,blackCell,redCell,redCell,redCell,blackCell,blackCell}};
    connectFourBoard.setConnectFourBoard(board2);
    // Test if red or black win
    assertFalse(connectFourBoard.CheckWin(Colour.BLACK));
    assertFalse(connectFourBoard.CheckWin(Colour.RED));

    // Set up horizontal winning board
    Cell[][] board3 = {{emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {blackCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {blackCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {blackCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {redCell,blackCell,emptyCell,redCell,redCell,redCell,redCell}};
    connectFourBoard.setConnectFourBoard(board3);
    // Test if red or black win
    assertFalse(connectFourBoard.CheckWin(Colour.BLACK));
    assertTrue(connectFourBoard.CheckWin(Colour.RED));

    // Set up blocked vertical win board
    Cell[][] board4 = {{redCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {redCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {redCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {blackCell,blackCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {redCell,blackCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {redCell,blackCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell}};
    connectFourBoard.setConnectFourBoard(board4);
    // Test if red or black win
    assertFalse(connectFourBoard.CheckWin(Colour.BLACK));
    assertFalse(connectFourBoard.CheckWin(Colour.RED));

    // Set up vertical winning board
    Cell[][] board5 = {{emptyCell,emptyCell,emptyCell,redCell,emptyCell,emptyCell,emptyCell},
                       {emptyCell,emptyCell,emptyCell,redCell,emptyCell,emptyCell,emptyCell},
                       {blackCell,emptyCell,emptyCell,redCell,emptyCell,emptyCell,emptyCell},
                       {blackCell,blackCell,blackCell,redCell,emptyCell,emptyCell,emptyCell},
                       {redCell,blackCell,redCell,blackCell,redCell,blackCell,redCell},
                       {redCell,blackCell,redCell,blackCell,redCell,blackCell,redCell}};
    connectFourBoard.setConnectFourBoard(board5);
    // Test if red or black win
    assertFalse(connectFourBoard.CheckWin(Colour.BLACK));
    assertTrue(connectFourBoard.CheckWin(Colour.RED));


    // Set up blocked / diagonal win board
    Cell[][] board6 = {{emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {emptyCell,emptyCell,emptyCell,redCell,emptyCell,emptyCell,emptyCell},
                       {emptyCell,emptyCell,blackCell,blackCell,redCell,redCell,emptyCell},
                       {redCell,blackCell,blackCell,redCell,redCell,blackCell,blackCell},
                       {blackCell,blackCell,redCell,blackCell,redCell,blackCell,blackCell}};
    connectFourBoard.setConnectFourBoard(board6);
    // Test if red or black win
    assertFalse(connectFourBoard.CheckWin(Colour.BLACK));
    assertFalse(connectFourBoard.CheckWin(Colour.RED));

    // Set up / diagonal winning board
    Cell[][] board7 = {{emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,redCell},
                       {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,redCell,redCell},
                       {emptyCell,emptyCell,emptyCell,emptyCell,redCell,blackCell,blackCell},
                       {emptyCell,emptyCell,emptyCell,redCell,blackCell,blackCell,blackCell},
                       {redCell,emptyCell,emptyCell,blackCell,redCell,blackCell,redCell}};
    connectFourBoard.setConnectFourBoard(board7);
    // Test if red or black win
    assertFalse(connectFourBoard.CheckWin(Colour.BLACK));
    assertTrue(connectFourBoard.CheckWin(Colour.RED));

    // Set up blocked \ diagonal win board
    Cell[][] board8 = {{emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {emptyCell,emptyCell,emptyCell,emptyCell,blackCell,emptyCell,emptyCell},
                       {blackCell,emptyCell,emptyCell,redCell,emptyCell,emptyCell,emptyCell},
                       {redCell,blackCell,blackCell,redCell,redCell,emptyCell,emptyCell},
                       {redCell,blackCell,blackCell,redCell,redCell,redCell,emptyCell}};
    connectFourBoard.setConnectFourBoard(board8);
    // Test if red or black win
    assertFalse(connectFourBoard.CheckWin(Colour.BLACK));
    assertFalse(connectFourBoard.CheckWin(Colour.RED));

    // Set up \ diagonal winning board
    Cell[][] board9 = {{blackCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {redCell,blackCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {redCell,blackCell,blackCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {redCell,blackCell,redCell,blackCell,emptyCell,emptyCell,emptyCell},
                       {blackCell,redCell,blackCell,redCell,blackCell,emptyCell,emptyCell},
                       {redCell,redCell,redCell,blackCell,redCell,blackCell,emptyCell}};
    connectFourBoard.setConnectFourBoard(board9);
    // Test if red or black win
    assertTrue(connectFourBoard.CheckWin(Colour.BLACK));
    assertFalse(connectFourBoard.CheckWin(Colour.RED));
  }
}