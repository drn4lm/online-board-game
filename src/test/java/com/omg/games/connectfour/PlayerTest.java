package com.omg.games.connectfour;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PlayerTest
{
  private final Player player = new Player(1,"a",Colour.RED,100);
  private final ConnectFourBoard connectFourBoard = new ConnectFourBoard();
  private final Checker redChecker = new Checker(Colour.RED);
  private final Checker blackChecker = new Checker(Colour.BLACK);
  private final Cell emptyCell = new Cell();
  private final Cell redCell = new Cell();
  private final Cell blackCell = new Cell();
  @Test
  void testDropChecker()
  {
    // Put red checker in red cell and black checker in black cell
    redCell.setChecker(redChecker);
    blackCell.setChecker(blackChecker);

    // Set up board with room in column
    Cell[][] board1 = {{emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {emptyCell,emptyCell,emptyCell,redCell,emptyCell,emptyCell,emptyCell},
                       {blackCell,emptyCell,emptyCell,redCell,emptyCell,emptyCell,emptyCell},
                       {blackCell,blackCell,blackCell,redCell,emptyCell,emptyCell,emptyCell},
                       {redCell,blackCell,redCell,blackCell,redCell,blackCell,emptyCell},
                       {redCell,blackCell,redCell,blackCell,redCell,blackCell,emptyCell}};
    connectFourBoard.setConnectFourBoard(board1);
    // Test dropping checker into column with room
    assertTrue(player.dropChecker(0, connectFourBoard));

    // Fill rightmost column
    for(int i = 0; i < 6; i++){
      player.dropChecker(6, connectFourBoard);
    }
    // Test dropping checker into full column
    assertFalse(player.dropChecker(6, connectFourBoard));
  }

  @Test
  void testForfeitGame()
  {
    assertEquals(player.forfeitGame(), GameStatus.RED_FORFEIT);
  }

  @Test
  void testTimeUp()
  {
    assertEquals(player.timeUp(), GameStatus.RED_TIME_UP);
  }
}