package com.omg.games.connect_four;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConnectFourBoardTest
{
  ConnectFourBoard connectFourBoard = new ConnectFourBoard();
  Cell cell = new Cell();
  Checker redChecker = new Checker(Colour.RED);
  Checker blackChecker = new Checker(Colour.BLACK);
  Cell emptyCell = new Cell();
  Cell redCell = new Cell();
  Cell blackCell = new Cell();

  @Test
  void testCheckValidColumn()
  {
    // Test with column with room
    assertTrue(connectFourBoard.checkValidColumn(4));
    // Fill column
    for(int i = 0; i < 6; i++) {
      cell.setChecker(redChecker);
      connectFourBoard.setCell(i, 4, cell);
    }
    // Test with full column
    assertFalse(connectFourBoard.checkValidColumn(4));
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
    /*
    redCell.setChecker(redChecker);
    blackCell.setChecker(blackChecker);

    // Set up blocked horizontal win board
    Cell[][] connectFourBoard = {{emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell}};
    assertFalse();
    // Set up horizontal winning board
    Cell[][] connectFourBoard = {{emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell}};

    // Set up blocked vertical win board
    Cell[][] connectFourBoard = {{emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell}};

    // Set up vertical winning board
    Cell[][] connectFourBoard = {{emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell}};

    // Set up blocked / diagonal win board
    Cell[][] connectFourBoard = {{emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell}};

    // Set up / diagonal winning board
    Cell[][] connectFourBoard = {{emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell}};

    // Set up blocked \ diagonal win board
    Cell[][] connectFourBoard = {{emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell}};

    // Set up \ diagonal winning board
    Cell[][] connectFourBoard = {{emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                                 {emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell}};
  */
  }
}