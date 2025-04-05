package com.omg.games.connectfour;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.omg.gameframework.GameTimer;

import org.junit.jupiter.api.Test;

class ConnectFourGameTest
{
  private final int             playerTimeLimit = 20;
  private final ConnectFourGame connectFourGame = new ConnectFourGame(1, "a", 2, "b", playerTimeLimit);
  private final Checker         redChecker      = new Checker(Colour.RED);
  private final Checker         blackChecker    = new Checker(Colour.BLACK);
  private final Cell            emptyCell       = new Cell();
  private final Cell            redCell         = new Cell();
  private final Cell            blackCell       = new Cell();
  private       Player          initialPlayer;
  int testPlayerActionTimeLimit; // The time limit for timer related player actions for testing purposes

  // Test the playerForfeit function
  @Test
  void testPlayerForfeit()
  {
    assertNull(connectFourGame.getGameStatus());
    // Player forfeits
    connectFourGame.playerForfeit(connectFourGame.getCurrentPlayer());
    // Check the colour of the player who is forfeiting
    if (connectFourGame.getCurrentPlayer().getColour() == Colour.BLACK)
    {
      assertEquals(GameStatus.BLACK_FORFEIT, connectFourGame.getGameStatus());
    } else
    {
      assertEquals(GameStatus.RED_FORFEIT, connectFourGame.getGameStatus());
    }
  }

  // Test having players each play multiple moves
  @Test
  void testPlayerMove() throws InterruptedException
  {
    testPlayerActionTimeLimit = 3;

    redCell.setChecker(redChecker);
    blackCell.setChecker(blackChecker);

    // Track the player whose turn it is initially
    initialPlayer = connectFourGame.getCurrentPlayer();

    int column = 0;

    // Set the game to start upon timer expiry
    GameTimer startGameTimer = new GameTimer(1);
    startGameTimer.start(new startGameInstance());

    for (int i = 0; i < 4; i++)
    {
      // Test whether player switched
      // On even number loop iterations current player should be the same as initial player
      if (i % 2 == 0){
        assertEquals(initialPlayer, connectFourGame.getCurrentPlayer());
      }
      // On odd number loop iterations current player should not be the same as initial player
      else{
        assertNotEquals(initialPlayer, connectFourGame.getCurrentPlayer());
      }

      // Set up timer to trigger player move
      GameTimer gameTimer = new GameTimer(testPlayerActionTimeLimit);
      gameTimer.start(new playerMoveInstance(column));

      // Wait until player move is finished
      Thread.sleep((testPlayerActionTimeLimit + 1) * 1000L);

      // Test that game is still in progress
      assertEquals(GameStatus.IN_PROGRESS, connectFourGame.getGameStatus());
    }
  }

  // Class to run startGame on timer end
  private class startGameInstance implements Runnable
  {
    // Override run function of Runnable interface
    @Override
    public void run()
    {
      try
      {
        connectFourGame.startGame();
      }
      catch (InterruptedException e) {
        throw new RuntimeException(e);
      }
    }
  }

  // Class to run playerMove on timer end
  private class playerMoveInstance implements Runnable
  {
    int column;

    // Constructor for playerMoveInstance
    public playerMoveInstance(int column)
    {
      this.column = column;
    }

    // Override run function of Runnable interface
    @Override
    public void run()
    {
      connectFourGame.playerMove(column);
    }
  }

  // Class to run playerForfeit on timer end
  private class playerForfeitInstance implements Runnable
  {
    // Override run function of Runnable interface
    @Override
    public void run()
    {
      connectFourGame.playerForfeit(connectFourGame.getCurrentPlayer());
    }
  }

  // Test player running out of time
  @Test
  void startGamePlayerTimeUp() throws InterruptedException
  {
    testPlayerActionTimeLimit = 3;

    redCell.setChecker(redChecker);
    blackCell.setChecker(blackChecker);

    int column = 0;

    // Set the game to start upon timer expiry
    GameTimer startGameTimer = new GameTimer(1);
    startGameTimer.start(new startGameInstance());

    // Set up timer to trigger player 1 move
    GameTimer gameTimer = new GameTimer(testPlayerActionTimeLimit);
    gameTimer.start(new playerMoveInstance(column));

    // Wait until player move is finished
    Thread.sleep((testPlayerActionTimeLimit + 1) * 1000L);

    // Set up timer to trigger player 2 move
    gameTimer = new GameTimer(testPlayerActionTimeLimit);
    gameTimer.start(new playerMoveInstance(column));

    // Wait until player move is finished
    Thread.sleep((testPlayerActionTimeLimit + 1) * 1000L);

    // Player 1 runs out of time
    Thread.sleep((playerTimeLimit+1)* 1000L);

    if(connectFourGame.getCurrentPlayer().getColour() == Colour.BLACK)
    {
      // Test that black player has run out of time
      assertEquals(GameStatus.BLACK_TIME_UP, connectFourGame.getGameStatus());
    }
    else
    {
      // Test that red player has run out of time
      assertEquals(GameStatus.RED_TIME_UP, connectFourGame.getGameStatus());
    }
  }

  // Test main loop when player forfeits
  @Test
  void testStartGameForfeit() throws InterruptedException
  {
    GameStatus endGameStatus;

    // Check that game is not started
    assertNull(connectFourGame.getGameStatus());

    // Set up timer to trigger player forfeit during a player's turn
    GameTimer gameTimer = new GameTimer(testPlayerActionTimeLimit);

    // Start the timer
    gameTimer.start(new playerForfeitInstance());

    // Call the startGame function
    endGameStatus = connectFourGame.startGame();

    // Wait for startGame to complete.
    Thread.sleep((playerTimeLimit + 1) * 1000);

    // Test that game status is reflects player forfeit
    if (connectFourGame.getCurrentPlayer().getColour() == Colour.BLACK)
    {
      assertEquals(GameStatus.BLACK_FORFEIT, endGameStatus);
    } else
    {
      assertEquals(GameStatus.RED_FORFEIT, endGameStatus);
    }
  }

  // Test main loop when a draw occurs
  @Test
  void testStartGameDraw() throws InterruptedException
  {
    testPlayerActionTimeLimit = 10;
    GameStatus endGameStatus;

    // Set up timer to trigger player forfeit during a player's turn
    GameTimer gameTimer = new GameTimer(testPlayerActionTimeLimit);

    redCell.setChecker(redChecker);
    blackCell.setChecker(blackChecker);

    // Set connectFourBoard to specific value
    Cell[][] board = {{blackCell, redCell, blackCell, redCell, blackCell, redCell, emptyCell},
                      {blackCell, redCell, blackCell, redCell, blackCell, redCell, blackCell},
                      {blackCell, redCell, blackCell, redCell, blackCell, redCell, blackCell},
                      {redCell, blackCell, redCell, blackCell, redCell, blackCell, redCell},
                      {redCell, blackCell, redCell, blackCell, redCell, blackCell, redCell},
                      {redCell, blackCell, redCell, blackCell, redCell, blackCell, redCell}};
    connectFourGame.getConnectFourBoard().setConnectFourBoard(board);

    // Start the timer
    gameTimer.start(new playerMoveInstance(6));

    // Call the startGame function
    endGameStatus = connectFourGame.startGame();

    // Wait for enough time for player timer to run out if there is no win.
    Thread.sleep((playerTimeLimit + 1) * 1000);

    // Test that a draw was reached
    assertEquals(GameStatus.DRAW, endGameStatus);
  }

  // Test main game loop when player wins
  @Test
  void testStartGameWin() throws InterruptedException
  {
    testPlayerActionTimeLimit = 10;
    GameStatus endGameStatus;

    // Set up timer to trigger player forfeit during a player's turn
    GameTimer gameTimer = new GameTimer(testPlayerActionTimeLimit);

    redCell.setChecker(redChecker);
    blackCell.setChecker(blackChecker);

    // Set connectFourBoard to specific value
    Cell[][] board1 = {{emptyCell, emptyCell, emptyCell, emptyCell, emptyCell, emptyCell, emptyCell},
                       {emptyCell, emptyCell, emptyCell, redCell, emptyCell, emptyCell, emptyCell},
                       {blackCell, emptyCell, emptyCell, redCell, emptyCell, emptyCell, emptyCell},
                       {blackCell, blackCell, blackCell, redCell, emptyCell, emptyCell, emptyCell},
                       {redCell, blackCell, redCell, blackCell, redCell, blackCell, redCell},
                       {redCell, blackCell, redCell, blackCell, redCell, blackCell, redCell}};
    connectFourGame.getConnectFourBoard().setConnectFourBoard(board1);

    // Track the initial player
    initialPlayer = connectFourGame.getCurrentPlayer();

    // Place in 2nd column if player is black
    if (initialPlayer.getColour() == Colour.BLACK)
    {
      // Start the timer
      gameTimer.start(new playerMoveInstance(1));
    }
    // Place in middle column if player is red
    else
    {
      // Start the timer
      gameTimer.start(new playerMoveInstance(3));
    }

    // Call the startGame function
    endGameStatus = connectFourGame.startGame();

    // Wait for enough time for player timer to run out if there is no win.
    Thread.sleep((playerTimeLimit + 1) * 1000);

    // Test that a player has won
    if (initialPlayer.getColour() == Colour.BLACK)
    {
      assertEquals(GameStatus.BLACK_WON, endGameStatus);
    } else
    {
      assertEquals(GameStatus.RED_WON, endGameStatus);
    }
  }
}