package com.omg.games;

import com.omg.gameframework.GameTimer;
import com.omg.games.tictactoe.GameState;
import com.omg.games.tictactoe.Player;
import com.omg.games.tictactoe.TicTacToeGameNew;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class TicTacToeGamesTestNewOld {
  private TicTacToeGameNew game;
  private Player           initialPlayer;

  // Class to run startGame on timer end
  private class startGameInstance implements Runnable
  {
    // Override run function of Runnable interface
    @Override
    public void run()
    {
      try
      {
        game.startGame();
      }
      catch (InterruptedException e) {
        throw new RuntimeException(e);
      }
    }
  }

  @BeforeEach
  public void Set_Up() throws InterruptedException
  {
    game = new TicTacToeGameNew(1, "1", 2, "2", 20);
    initialPlayer = game.getCurrentPlayer();
    // Start game
    GameTimer gameTimer = new GameTimer(1);
    gameTimer.start(new startGameInstance());
    Thread.sleep(2000);
  }

  @Test
  public void Make_Move_And_Toggle() {
    game.playerMove(0,0);
    assertNotEquals(initialPlayer, game.getCurrentPlayer());
  }

  @Test
  public void Win_Row() {
    game.playerMove(0,0);
    game.playerMove(1, 0);
    game.playerMove(0, 1);
    game.playerMove(1, 1);
    boolean win = game.playerMove(0, 2);
    assertTrue(win);
  }

  @Test
  public void Test_Draw() {
    game.playerMove(0, 0);
    game.playerMove(0, 1);
    game.playerMove(0, 2);
    game.playerMove(1, 1);
    game.playerMove(1, 0);
    game.playerMove(1, 2);
    game.playerMove(2, 1);
    game.playerMove(2, 0);
    game.playerMove(2, 2);
    assertEquals(GameState.DRAW, game.getGameState());
  }

  @Test
  public void Cannot_Overwrite_Cell() {
    game.playerMove(0, 0);
    boolean moveAccepted = game.playerMove(0, 0);
    assertFalse(moveAccepted);
  }

  @Test
  public void Win_Column() {
    game.playerMove(0, 0);
    game.playerMove(0, 1);
    game.playerMove(1, 0);
    game.playerMove(1, 1);
    boolean win = game.playerMove(2, 0);
    assertTrue(win);
  }
  @Test
  public void Win_Diagonal() {
    game.playerMove(0, 0);
    game.playerMove(0, 1);
    game.playerMove(1, 1);
    game.playerMove(0, 2);
    boolean win = game.playerMove(2, 2);
    assertTrue(win);
  }
  @Test
  public void Win_AntiDiagonal() {
    game.playerMove(0, 2);
    game.playerMove(0, 1);
    game.playerMove(1, 1);
    game.playerMove(1, 0);
    boolean win = game.playerMove(2, 0);
    assertTrue(win);
  }
}
