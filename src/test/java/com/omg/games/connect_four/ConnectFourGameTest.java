package com.omg.games.connect_four;

import com.omg.gameframework.GameTimer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConnectFourGameTest
{
  private ConnectFourGame connectFourGame = new ConnectFourGame(1,"a",2,"b",20);
  private final Checker redChecker = new Checker(Colour.RED);
  private final Checker blackChecker = new Checker(Colour.BLACK);
  private final Cell emptyCell = new Cell();
  private final Cell redCell = new Cell();
  private final Cell blackCell = new Cell();

  @Test
  void testPlayerForfeit()
  {
      assertNull(connectFourGame.gameStatus);
    // Player forfeits
    connectFourGame.playerForfeit(connectFourGame.currentPlayer);
    // Check the colour of the player who is forfeiting
    if (connectFourGame.currentPlayer.getColour() == Colour.BLACK) {
      assertEquals(GameStatus.BLACK_FORFEIT, connectFourGame.gameStatus);
    }
    else {
      assertEquals(GameStatus.RED_FORFEIT, connectFourGame.gameStatus);
    }
  }

  @Test
  void testPlayerMove()
  {
    // Track the player whose turn it is initially
    Player initialPlayer = connectFourGame.currentPlayer;

    //


    // Test that player switching is working
    assertNotEquals(initialPlayer, connectFourGame.currentPlayer);
  }

  Runnable runPlayerMove(){
    connectFourGame.playerMove(3);
    return null;
  }

  Runnable runPlayerForfeit(){
    System.out.println("Entered runPlayerForfeit");
    connectFourGame.playerForfeit(connectFourGame.currentPlayer);
    return null;
  }
  @Test
  void testStartGame() throws InterruptedException
  {
    int uiDurationInSeconds = 10;

    redCell.setChecker(redChecker);
    blackCell.setChecker(blackChecker);

    /*
    Cell[][] board1 = {{emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell,emptyCell},
                       {emptyCell,emptyCell,emptyCell,redCell,emptyCell,emptyCell,emptyCell},
                       {blackCell,emptyCell,emptyCell,redCell,emptyCell,emptyCell,emptyCell},
                       {blackCell,blackCell,blackCell,redCell,emptyCell,emptyCell,emptyCell},
                       {redCell,blackCell,redCell,blackCell,redCell,blackCell,redCell},
                       {redCell,blackCell,redCell,blackCell,redCell,blackCell,redCell}};
    connectFourGame.connectFourBoard.setConnectFourBoard(board1);
    */

    assertEquals(null, connectFourGame.gameStatus);

    // Set up timer to trigger player forfeit during a player's turn
    GameTimer gameTimer = new GameTimer(uiDurationInSeconds);
    // Start the timer
    gameTimer.start(runPlayerForfeit());
    System.out.println("gameTimer running: " + gameTimer.isRunning());

    // Call the startGame function
    connectFourGame.startGame();

    // Wait for startGame to complete.
    Thread.sleep(21000);
    System.out.println("gameTimer running: " + gameTimer.isRunning());
    if (connectFourGame.currentPlayer.getColour() == Colour.BLACK) {
      assertEquals(GameStatus.BLACK_FORFEIT, connectFourGame.gameStatus);
    }
    else{
      assertEquals(GameStatus.RED_FORFEIT, connectFourGame.gameStatus);
    }



/*
    gameTimer = new GameTimer(uiDurationInSeconds);
    gameTimer.start(runPlayerMove());



    assertEquals(GameStatus.IN_PROGRESS, connectFourGame.gameStatus);
    */
  }
}