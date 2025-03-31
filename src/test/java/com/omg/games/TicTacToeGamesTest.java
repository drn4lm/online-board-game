package com.omg.games;

import com.omg.games.TicTacToeGame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class TicTacToeGamesTest {
  private TicTacToeGame game;

  @BeforeEach
  public void Set_Up() {
    game = new TicTacToeGame();
  }

  @Test
  public void Initial_Player() {
    assertEquals('X', game.getCurrentPlayer());
  }

  @Test
  public void Make_Move_And_Toggle() {
    game.makeMove(0, 0);
    assertEquals('O', game.getCurrentPlayer());
  }

  @Test
  public void Win_Row() {
    game.makeMove(0, 0); // X
    game.makeMove(1, 0); // O
    game.makeMove(0, 1); // X
    game.makeMove(1, 1); // O
    boolean win = game.makeMove(0, 2); // X
    assertTrue(win);
    assertEquals(1, game.getScoreX());
  }

  @Test
  public void Test_Draw() {
    game.makeMove(0, 0); // X
    game.makeMove(0, 1); // O
    game.makeMove(0, 2); // X
    game.makeMove(1, 1); // O
    game.makeMove(1, 0); // X
    game.makeMove(1, 2); // O
    game.makeMove(2, 1); // X
    game.makeMove(2, 0); // O
    game.makeMove(2, 2); // X
    assertTrue(game.isDraw());
  }

  @Test
  public void Reset() {
    game.makeMove(0, 0);
    game.resetBoard();
    assertEquals('X', game.getCurrentPlayer());
    assertFalse(game.checkWin());
  }

  @Test
  public void Cannot_Overwrite_Cell() {
    game.makeMove(0, 0);
    boolean moveAccepted = game.makeMove(0, 0);
    assertFalse(moveAccepted);
  }

  @Test
  public void Win_Column() {
    game.makeMove(0, 0); // X
    game.makeMove(0, 1); // O
    game.makeMove(1, 0); // X
    game.makeMove(1, 1); // O
    boolean win = game.makeMove(2, 0); // X
    assertTrue(win);
    assertEquals(1, game.getScoreX());
  }
  @Test
  public void Win_Diagonal() {
    game.makeMove(0, 0);
    game.makeMove(0, 1);
    game.makeMove(1, 1);
    game.makeMove(0, 2);
    boolean win = game.makeMove(2, 2);
    assertTrue(win);
  }
  @Test
  public void Win_AntiDiagonal() {
    game.makeMove(0, 2);
    game.makeMove(0, 1);
    game.makeMove(1, 1);
    game.makeMove(1, 0);
    boolean win = game.makeMove(2, 0);
    assertTrue(win);
  }

}
