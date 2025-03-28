package com.omg.games;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class GameManagerTest
{
  @Test
  public void testDoesGameExist()
  {
    var gameManager = GameManager.getInstance();
    assertTrue(gameManager.doesGameExist("chess"), "chess is a valid game");
    assertTrue(gameManager.doesGameExist("tictactoe"), "tictactoe is a valid game");
    assertTrue(gameManager.doesGameExist("connectfour"), "connectfour is a valid game");
    assertFalse(gameManager.doesGameExist("backgammon"), "backgammon is not a valid game");
  }
}
