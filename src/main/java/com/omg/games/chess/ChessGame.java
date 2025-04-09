package com.omg.games.chess;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;

/**
 * ChessGame is a class consisting of the chess game with two players and the
 * current game status.
 */
public class ChessGame
{

  ChessBoard           board;
  private final Player player1;
  private final Player player2;
  private Player       currentPlayer;
  private GameStatus   gameStatus;
  private List<Player> players;                                     // A list containing the two players in the game
  private boolean      secondPlayerStarted = false;                 // Boolean representing whether the player whose turn
                                                                    // is second has had a turn or not
  Random               random;                                      // Random number generator
  CountDownLatch       countDownLatch      = new CountDownLatch(1); // A latch to wait for a game ending status
                                                                    // before ending the game

  /**
   * Constructor for the ChessGame class
   */
  public ChessGame(int playerOneID, String playerOneName, int playerTwoID, String playerTwoName, int timeLimitInSeconds)
  {
    // Initialize random to randomly set player colour and who starts first
    random = new Random();

    // Initialize players
    players = new ArrayList<>();

    // Randomly select player colour
    if (random.nextBoolean())
    {
      // Create Black player 1 and add them to players list
      player1 = new Player(playerOneID, playerOneName, PieceColor.BLACK, timeLimitInSeconds);
      addPlayerToPlayers(player1);

      // Create White player 2 and add them to players list
      player2 = new Player(playerTwoID, playerTwoName, PieceColor.WHITE, timeLimitInSeconds);
      addPlayerToPlayers(player2);
      // White player goes first
      setCurrentPlayer(players.get(1));
    } else
    {
      // Create white player 1 and add them to players list
      player1 = new Player(playerOneID, playerOneName, PieceColor.WHITE, timeLimitInSeconds);
      addPlayerToPlayers(player1);
      // White player goes first
      setCurrentPlayer(players.getFirst());

      // Create black player 2 and add them to players list
      player2 = new Player(playerTwoID, playerTwoName, PieceColor.BLACK, timeLimitInSeconds);
      addPlayerToPlayers(player2);
    }

    // Create arraylist for chess pieces
    player1.setPieces(new ArrayList<ChessPiece>());
    player2.setPieces(new ArrayList<ChessPiece>());

    // Create chessboard
    board = new ChessBoard();
    board.setBoard();

    for (int i = 0; i < 8; i++)
    {
      // Create new pawns
      ChessPiece whitePawn = new Pawn(PieceType.PAWN, PieceColor.WHITE, new Vector2(i, 1));
      ChessPiece blackPawn = new Pawn(PieceType.PAWN, PieceColor.BLACK, new Vector2(i, 6));
      // Check colour of player 1
      if (players.getFirst().getColor() == PieceColor.WHITE)
      {
        // Give player 1 white pawns
        players.getFirst().getPieces().add(whitePawn);
        // Give player 2 black pawns
        players.get(1).getPieces().add(blackPawn);
      } else
      {
        // Give player 1 black pawns
        players.getFirst().getPieces().add(blackPawn);
        // Give player 2 white pawns
        players.get(1).getPieces().add(whitePawn);
      }
      // Set pawns on board
      board.setPieceAt(whitePawn.getPosition(), whitePawn);
      board.setPieceAt(blackPawn.getPosition(), blackPawn);
    }

    ChessPiece[] whitePieces = { new Rook(PieceColor.WHITE, new Vector2(0, 0)), new Knight(PieceColor.WHITE, new Vector2(1, 0)), new Bishop(PieceColor.WHITE, new Vector2(2, 0)), new Queen(PieceColor.WHITE, new Vector2(3, 0)), new King(PieceColor.WHITE, new Vector2(4, 0)), new Bishop(PieceColor.WHITE, new Vector2(5, 0)), new Knight(PieceColor.WHITE, new Vector2(6, 0)), new Rook(PieceColor.WHITE, new Vector2(7, 0)) };

    ChessPiece[] blackPieces = { new Rook(PieceColor.BLACK, new Vector2(0, 7)), new Knight(PieceColor.BLACK, new Vector2(1, 7)), new Bishop(PieceColor.BLACK, new Vector2(2, 7)), new Queen(PieceColor.BLACK, new Vector2(3, 7)), new King(PieceColor.BLACK, new Vector2(4, 7)), new Bishop(PieceColor.BLACK, new Vector2(5, 7)), new Knight(PieceColor.BLACK, new Vector2(6, 7)), new Rook(PieceColor.BLACK, new Vector2(7, 7)) };

    for (int i = 0; i < whitePieces.length; i++)
    {
      // Check colour of player 1
      if (players.getFirst().getColor() == PieceColor.WHITE)
      {
        // Player 1 is white
        players.getFirst().getPieces().add(whitePieces[i]);
      } else
      {
        // Player 2 is white
        players.get(1).getPieces().add(whitePieces[i]);
      }
      board.setPieceAt(whitePieces[i].getPosition(), whitePieces[i]);
    }

    for (int i = 0; i < blackPieces.length; i++)
    {
      // Check colour of player 2
      if (players.get(1).getColor() == PieceColor.BLACK)
      {
        // Player 2 is black
        players.get(1).getPieces().add(blackPieces[i]);
      } else
      {
        // Player 1 is black
        players.getFirst().getPieces().add(blackPieces[i]);
      }
      board.setPieceAt(blackPieces[i].getPosition(), blackPieces[i]);
    }
  }

  /**
   * Getter for the gameStatus variable
   *
   * @return gameStatus - the current status of the game
   */
  public GameStatus getGameStatus()
  {
    return gameStatus;
  }

  /**
   * Setter for the gameStatus variable
   *
   * @param gameStatus - the current status of the game
   */
  private void setGameStatus(GameStatus gameStatus)
  {
    this.gameStatus = gameStatus;
  }

  /**
   * Getter for the game board
   * 
   * @return - the board the game is being played on
   */
  public ChessBoard getBoard()
  {
    return board;
  }

  /**
   * Getter for the currentPlayer variable
   *
   * @return currentPlayer - The player whose turn it is currently
   */
  public Player getCurrentPlayer()
  {
    return currentPlayer;
  }

  /**
   * Setter for the currentPlayer variable
   *
   * @param currentPlayer - The player whose turn it is currently
   */
  private void setCurrentPlayer(Player currentPlayer)
  {
    this.currentPlayer = currentPlayer;
  }

  /**
   * Getter for Players list
   *
   * @return players - the list of players in the game of connect four
   */
  private List<Player> getPlayers()
  {
    return players;
  }

  /**
   * Function to add a player to the player list
   *
   * @param player - The player being added to the players list
   */
  private void addPlayerToPlayers(Player player)
  {
    players.add(player);
  }

  /**
   * Function to stop the timer of the current player, switch the current player
   * to the player whose turn it now is and start their timer.
   */
  public void switchPlayer()
  {
    // Stop player 1 timer and switch to player 2
    if (getPlayers().get(0) == getCurrentPlayer())
    {
      // Stop player 1 timer
      getCurrentPlayer().timer.pause();
      // Switch to player 2
      setCurrentPlayer(getPlayers().get(1));
      // Check whether timer should be started or resumed
      if (!secondPlayerStarted)
      {
        // Start player 2 timer
        getCurrentPlayer().timer.start(new playerTimeUp());
        secondPlayerStarted = true;
      } else
      {
        // Resume player 2 timer
        getCurrentPlayer().timer.resume();
      }
    }
    // Stop player 2 timer and switch to player 1
    else
    {
      // Stop player 2 timer
      getCurrentPlayer().timer.pause();
      // Switch to player 1
      setCurrentPlayer(getPlayers().getFirst());
      // Check whether timer should be started or resumed
      if (!secondPlayerStarted)
      {
        // Start player 1 timer
        getCurrentPlayer().timer.start(new playerTimeUp());
        secondPlayerStarted = true;
      } else
      {
        // resume player 1 timer
        getCurrentPlayer().timer.resume();
      }
    }
  }

  /**
   *
   * @param from  - vector of the original position of the piece
   * @param to    - vector of the new position of the piece
   * @param board - the game board being played on
   * @return - true if the piece move was successful, false otherwise
   */
  public boolean movePiece(Vector2 from, Vector2 to, ChessBoard board)
  {
    // Find the piece belonging to the current player at the source position.
    ChessPiece movingPiece = null;
    for (ChessPiece piece : getCurrentPlayer().getPieces())
    {
      if (piece.getPosition().getX() == from.getX() && piece.getPosition().getY() == from.getY())
      {
        movingPiece = piece;
        break;
      }
    }
    if (movingPiece == null)
    {
      // No piece at source position belongs to current player.
      return false;
    }

    // Save the original position for rollback.
    Vector2 originalPosition = new Vector2(movingPiece.getPosition().getX(), movingPiece.getPosition().getY());
    boolean validFound       = false;

    // Try all possible directions and steps (1 to 7) to see if any valid move lands
    // at 'to'.
    for (Direction direction : Direction.values())
    {
      for (int step = 1; step <= 7; step++)
      {
        if (movingPiece.validMove(direction, step))
        {
          // Simulate the move.
          movingPiece.move(direction, step);
          if (movingPiece.getPosition().getX() == to.getX() && movingPiece.getPosition().getY() == to.getY())
          {
            // Ensure the move does not leave the king in check.
            if (!isKingInCheck(currentPlayer, board))
            {
              validFound = true;
              break;
            }
          }
          // Revert if move is invalid.
          movingPiece.setPosition(originalPosition);
        }
      }
      if (validFound)
      {
        break;
      }
    }

    if (!validFound)
    {
      return false;
    }

    // Check if the destination is occupied.
    ChessPiece target = board.getPieceAt(to);
    if (target != null)
    {
      // Prevent capturing your own piece.
      if (target.getColor() == movingPiece.getColor())
      {
        movingPiece.setPosition(originalPosition);
        return false;
      }
      // Capture the opponent's piece.
      getOpponent().removePiece(target);
    }

    // Update the board.
    board.setPieceAt(originalPosition, null);
    board.setPieceAt(to, movingPiece);

    // After a successful move, check for game end conditions.
    if (isCheckmate(board))
    {
      // White player has been checkmated
      if (getCurrentPlayer().getColor() == PieceColor.BLACK)
      {
        setGameStatus(GameStatus.WHITE_CHECKMATE);
      }
      // Black player has been checkmated
      else
      {
        setGameStatus(GameStatus.BLACK_CHECKMATE);
      }
    } else if (isStalemate(board))
    {
      gameStatus = GameStatus.STALEMATE;
    } else
    {
      // If the game is still in progress, switch to the next player's turn.
      switchPlayer();
    }

    return true;
  }

  /**
   * Checks if the opponent's king has been checkmated
   * 
   * @param board - the board being player on
   * @return - true if there is a check, false otherwise
   */
  public boolean isCheckmate(ChessBoard board)
  {
    if (!isKingInCheck(currentPlayer, board))
    {
      return false;
    }

    ArrayList<ChessPiece> pieces = (ArrayList<ChessPiece>) currentPlayer.getPieces();
    int                   i      = 0;
    while (i < pieces.size())
    {
      ChessPiece piece    = pieces.get(i);
      Vector2    original = new Vector2(piece.getPosition().getX(), piece.getPosition().getY());

      int dirIndex = 0;
      while (dirIndex < Direction.values().length)
      {
        Direction direction = Direction.values()[dirIndex];
        int       step      = 1;

        while (step <= 7)
        {
          if (piece.validMove(direction, step))
          {
            piece.move(direction, step);
            if (!isKingInCheck(currentPlayer, board))
            {
              piece.setPosition(original);
              return false;
            }
            piece.setPosition(original);
          }
          step++;
        }
        dirIndex++;
      }
      i++;
    }
    return true;
  }

  /**
   * Check if the board state is a stalemate
   * 
   * @param board - the board the game is played on
   * @return - true if there is a stalemate, false otherwise
   */
  public boolean isStalemate(ChessBoard board)
  {
    if (isKingInCheck(currentPlayer, board))
    {
      return false;
    }

    ArrayList<ChessPiece> pieces = (ArrayList<ChessPiece>) currentPlayer.getPieces();
    int                   i      = 0;
    while (i < pieces.size())
    {
      ChessPiece piece    = pieces.get(i);
      Vector2    original = new Vector2(piece.getPosition().getX(), piece.getPosition().getY());

      int dirIndex = 0;
      while (dirIndex < Direction.values().length)
      {
        Direction direction = Direction.values()[dirIndex];
        int       step      = 1;

        while (step <= 7)
        {
          if (piece.validMove(direction, step))
          {
            piece.move(direction, step);
            if (!isKingInCheck(currentPlayer, board))
            {
              piece.setPosition(original);
              return false;
            }
            piece.setPosition(original);
          }
          step++;
        }
        dirIndex++;
      }
      i++;
    }
    return true;
  }

  /**
   * Checks if the player's king is in check
   * 
   * @param player - the player whose king's check status is being determined
   * @param board  - the board of the player
   * @return - true if the player king is in check, false otherwise
   */
  private boolean isKingInCheck(Player player, ChessBoard board)
  {
    ChessPiece            king         = null;
    ArrayList<ChessPiece> playerPieces = (ArrayList<ChessPiece>) player.getPieces();

    int i = 0;
    while (i < playerPieces.size())
    {
      ChessPiece piece = playerPieces.get(i);
      if (piece.getType() == PieceType.KING)
      {
        king = piece;
        break;
      }
      i++;
    }

    if (king == null)
    {
      return false;
    }

    Vector2 kingPos = king.getPosition();
    Player  opponent;
    if (player == player1)
    {
      opponent = player2;
    } else
    {
      opponent = player1;
    }

    ArrayList<ChessPiece> enemyPieces = (ArrayList<ChessPiece>) opponent.getPieces();
    int                   j           = 0;
    while (j < enemyPieces.size())
    {
      ChessPiece enemy       = enemyPieces.get(j);
      Vector2    originalPos = new Vector2(enemy.getPosition().getX(), enemy.getPosition().getY());

      int dirIndex = 0;
      while (dirIndex < Direction.values().length)
      {
        Direction direction = Direction.values()[dirIndex];
        int       step      = 1;
        while (step <= 7)
        {
          if (enemy.validMove(direction, step))
          {
            enemy.move(direction, step);
            Vector2 newPos = enemy.getPosition();

            if (newPos.getX() == kingPos.getX() && newPos.getY() == kingPos.getY())
            {
              enemy.setPosition(originalPos);
              return true;
            }

            enemy.setPosition(originalPos);
          }
          step++;
        }
        dirIndex++;
      }
      j++;
    }

    return false;
  }

  /**
   * Player chooses to forfeit
   *
   * @param player - the player who is forfeiting
   */
  public void playerForfeit(Player player)
  {
    // Set game status to reflect the forfeit of the player
    setGameStatus(player.forfeitGame());
    // Allow startGame to finish
    countDownLatch.countDown();
  }

  // Runnable class that is instantiated when the player's timer runs out
  private class playerTimeUp implements Runnable
  {

    /**
     * The function that is triggered upon timer run out
     */
    @Override
    public void run()
    {
      // Set the game state to reflect that a player ran out of time
      setGameStatus(getCurrentPlayer().timeUp());
      // Allow startGame to finish
      countDownLatch.countDown();
    }
  }

  /**
   * Return the player whose turn it is not currently
   * 
   * @return - the player whose turn it isn't
   */
  public Player getOpponent()
  {
    if (currentPlayer == getPlayers().getFirst())
    {
      return players.get(1);
    } else
    {
      return players.getFirst();
    }
  }

  /**
   * Function to run the game. Contains the game loop
   *
   * @return - the result of the game
   */
  public GameStatus startGame() throws InterruptedException
  {
    // Set game status to be in progress to reflect the game starting
    setGameStatus(GameStatus.IN_PROGRESS);

    // Start timer for the player who is going first
    getCurrentPlayer().timer.start(new playerTimeUp());

    // Wait until a gameStatus change releases latch
    countDownLatch.await();

    // Stop the timer of the current player as the game is over
    getCurrentPlayer().timer.stop();
    // End the game and return the result
    return getGameStatus();
  }
}
