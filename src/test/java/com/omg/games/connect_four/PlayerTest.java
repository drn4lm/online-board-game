package com.omg.games.connect_four;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest
{
  Player player = new Player(1,"a",Colour.RED,100);
  ConnectFourBoard connectFourBoard = new ConnectFourBoard();
  @Test
  void getPlayerID()
  {
    assertEquals(player.getPlayerID(),1);
  }

  @Test
  void getPlayerName()
  {
    assertEquals(player.getPlayerName(), "a");
  }

  @Test
  void getColour()
  {
    assertEquals(player.getColour(), Colour.RED);
  }

  @Test
  void dropChecker()
  {
    connectFourBoard.getConnectFourBoard();
    // Test dropping checker into row with room
    assertEquals(player.dropChecker(0,connectFourBoard), true);

    // Fill column 7
    for(int i = 0; i < 6; i++){
      player.dropChecker(6, connectFourBoard);
    }
    // Test dropping checker into full row
    assertEquals(player.dropChecker(6, connectFourBoard), false);
  }

  @Test
  void forfeitGame()
  {
    assertEquals(player.forfeitGame(), GameStatus.RED_FORFEIT);
  }

  @Test
  void timeUp()
  {
    assertEquals(player.timeUp(), GameStatus.RED_TIME_UP);
  }
}