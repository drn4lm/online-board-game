package com.omg.games.chess;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;

import com.omg.types.Result;

/**
 * ChessGame is a class consisting of the chess game with two players and the
 * current game status.
 */
public class ChessGame
{

  private ChessBoard           board;
  private final Player         player1;
  private final Player         player2;
  private Player               currentPlayer;
  private GameStatus           gameStatus;
  private final List<Player>   players;                                     // A list containing the two players in the game
  private boolean              secondPlayerStarted = false;                 // Tracks if the player who goes second has taken a turn yet
  private final Random         random;                                      // Random number generator
  private final CountDownLatch countDownLatch      = new CountDownLatch(1); // latch to wait for a final game status

  /**
   * Constructor for the ChessGame class
   */
  public ChessGame(int playerOneID, String playerOneName, int playerTwoID, String playerTwoName, int timeLimitInSeconds)
  {
    // Initialize random to randomly set player color and who starts first
    random = new Random();

    // Initialize player list
    players = new ArrayList<>();

    // Randomly assign colors to player1 / player2
    // and decide who goes first (white always goes first).
    if (random.nextBoolean())
    {
      // If true, player1 is BLACK, player2 is WHITE
      player1 = new Player(playerOneID, playerOneName, PieceColor.BLACK, timeLimitInSeconds);
      player2 = new Player(playerTwoID, playerTwoName, PieceColor.WHITE, timeLimitInSeconds);
      players.add(player1);
      players.add(player2);
      // White (player2) goes first
      setCurrentPlayer(players.get(1));
    } else
    {
      // player1 is WHITE, player2 is BLACK
      player1 = new Player(playerOneID, playerOneName, PieceColor.WHITE, timeLimitInSeconds);
      player2 = new Player(playerTwoID, playerTwoName, PieceColor.BLACK, timeLimitInSeconds);
      players.add(player1);
      players.add(player2);
      // White (player1) goes first
      setCurrentPlayer(players.get(0));
    }

    // Prepare piece lists
    player1.setPieces(new ArrayList<ChessPiece>());
    player2.setPieces(new ArrayList<ChessPiece>());

    // Create and initialize the chessboard
    board = new ChessBoard();
    board.setBoard();

    // Set up pawns
    for (int i = 0; i < 8; i++)
    {
      ChessPiece whitePawn = new Pawn(PieceType.PAWN, PieceColor.WHITE, new Vector2(i, 1));
      ChessPiece blackPawn = new Pawn(PieceType.PAWN, PieceColor.BLACK, new Vector2(i, 6));

      // If the first player is WHITE, they get white pawns; otherwise they get black
      // pawns
      if (players.get(0).getColor() == PieceColor.WHITE)
      {
        players.get(0).getPieces().add(whitePawn);
        players.get(1).getPieces().add(blackPawn);
      } else
      {
        players.get(0).getPieces().add(blackPawn);
        players.get(1).getPieces().add(whitePawn);
      }
      board.setPieceAt(whitePawn.getPosition(), whitePawn);
      board.setPieceAt(blackPawn.getPosition(), blackPawn);
    }

    // White major pieces
    ChessPiece[] whitePieces = { new Rook(PieceColor.WHITE, new Vector2(0, 0)), new Knight(PieceColor.WHITE, new Vector2(1, 0)), new Bishop(PieceColor.WHITE, new Vector2(2, 0)), new Queen(PieceColor.WHITE, new Vector2(3, 0)), new King(PieceColor.WHITE, new Vector2(4, 0)), new Bishop(PieceColor.WHITE, new Vector2(5, 0)), new Knight(PieceColor.WHITE, new Vector2(6, 0)), new Rook(PieceColor.WHITE, new Vector2(7, 0)) };

    // Black major pieces
    ChessPiece[] blackPieces = { new Rook(PieceColor.BLACK, new Vector2(0, 7)), new Knight(PieceColor.BLACK, new Vector2(1, 7)), new Bishop(PieceColor.BLACK, new Vector2(2, 7)), new Queen(PieceColor.BLACK, new Vector2(3, 7)), new King(PieceColor.BLACK, new Vector2(4, 7)), new Bishop(PieceColor.BLACK, new Vector2(5, 7)), new Knight(PieceColor.BLACK, new Vector2(6, 7)), new Rook(PieceColor.BLACK, new Vector2(7, 7)) };

    // Assign the white array
    for (ChessPiece piece : whitePieces)
    {
      if (players.get(0).getColor() == PieceColor.WHITE)
      {
        players.get(0).getPieces().add(piece);
      } else
      {
        players.get(1).getPieces().add(piece);
      }
      board.setPieceAt(piece.getPosition(), piece);
    }

    // Assign the black array
    for (ChessPiece piece : blackPieces)
    {
      if (players.get(1).getColor() == PieceColor.BLACK)
      {
        players.get(1).getPieces().add(piece);
      } else
      {
        players.get(0).getPieces().add(piece);
      }
      board.setPieceAt(piece.getPosition(), piece);
    }
  }

  /** Returns the current status of the game. */
  public GameStatus getGameStatus()
  {
    return gameStatus;
  }

  /** Sets the current status of the game. */
  private void setGameStatus(GameStatus gameStatus)
  {
    this.gameStatus = gameStatus;
  }

  /** Returns the chessboard. */
  public ChessBoard getBoard()
  {
    return board;
  }

  /** Returns the current player (whose turn it is). */
  public Player getCurrentPlayer()
  {
    return currentPlayer;
  }

  /** Sets the current player (whose turn it is). */
  private void setCurrentPlayer(Player currentPlayer)
  {
    this.currentPlayer = currentPlayer;
  }

  /** Switches the active player (and handles timer start/stop logic). */
  public void switchPlayer()
  {
    // If the current player is the first in the list
    if (players.get(0) == getCurrentPlayer())
    {
      getCurrentPlayer().timer.pause();
      // Switch to second player
      setCurrentPlayer(players.get(1));

      // Start or resume second player's timer
      if (!secondPlayerStarted)
      {
        getCurrentPlayer().timer.start(new playerTimeUp());
        secondPlayerStarted = true;
      } else
      {
        getCurrentPlayer().timer.resume();
      }
    } else
    {
      // Current player is the second, so switch to first
      getCurrentPlayer().timer.pause();
      setCurrentPlayer(players.get(0));

      // Start or resume first player's timer
      if (!secondPlayerStarted)
      {
        getCurrentPlayer().timer.start(new playerTimeUp());
        secondPlayerStarted = true;
      } else
      {
        getCurrentPlayer().timer.resume();
      }
    }
  }

  /**
   * Attempts to move a piece from 'from' to 'to' on the board.
   *
   * @param from  the source square
   * @param to    the destination square
   * @param board the chessboard
   * @return a Result indicating success/failure
   */
  public Result<Void> movePiece(Vector2 from, Vector2 to, ChessBoard board)
  {
    // Find a piece at 'from'
    ChessPiece movingPiece = board.getPieceAt(from);
    if (movingPiece == null)
    {
      return Result.failure("No piece at the 'from' position.");
    }

    // Check that the piece belongs to the current player
    if (movingPiece.getColor() != getCurrentPlayer().getColor())
    {
      return Result.failure("That piece does not belong to the current player.");
    }

    // Attempt the move
    Vector2      originalPosition = new Vector2(movingPiece.getPosition());
    Result<Void> moveResult       = movingPiece.move(to, board);
    if (moveResult.failed())
    {
      return Result.failure("Piece cannot move there: " + moveResult.getErrorMessage());
    }

    // If this move leaves the current player's king in check, rollback
    if (isKingInCheck(getCurrentPlayer(), board))
    {
      // revert the piece's position
      movingPiece.getPosition().set(originalPosition);
      return Result.failure("Illegal move: would leave own king in check.");
    }

    // Handle capture (if the square was occupied by an opponent)
    ChessPiece target = board.getPieceAt(to);
    if (target != null && target != movingPiece)
    {
      // If same color, revert
      if (movingPiece.getColor() == target.getColor())
      {
        movingPiece.getPosition().set(originalPosition);
        return Result.failure("Cannot capture a piece of the same color.");
      }
      // Otherwise, remove from opponent’s piece list
      getOpponent().removePiece(target);
    }

    // Update the board itself
    board.setPieceAt(originalPosition, null);
    board.setPieceAt(to, movingPiece);

    // Check game-end conditions
    if (isCheckmate(board))
    {
      // currentPlayer just moved, so the opponent is checkmated
      if (getCurrentPlayer().getColor() == PieceColor.WHITE)
      {
        setGameStatus(GameStatus.BLACK_CHECKMATE);
      } else
      {
        setGameStatus(GameStatus.WHITE_CHECKMATE);
      }
      // Release the latch so startGame() can end
      countDownLatch.countDown();
    } else if (isStalemate(board))
    {
      setGameStatus(GameStatus.STALEMATE);
      countDownLatch.countDown();
    } else
    {
      // Continue the game with the next player
      switchPlayer();
    }

    return Result.success();
  }

  /**
   * Checks if the opponent's king has been checkmated.
   */
  public boolean isCheckmate(ChessBoard board)
  {
    // If the current player's king is not in check, not checkmate.
    if (!isKingInCheck(getCurrentPlayer(), board))
    {
      return false;
    }

    // Attempt to find at least one move that removes the check
    for (ChessPiece piece : getCurrentPlayer().getPieces())
    {
      Vector2 original = new Vector2(piece.getPosition());
      // Try every square on the board
      for (int x = 0; x < 8; x++)
      {
        for (int y = 0; y < 8; y++)
        {
          Vector2 target = new Vector2(x, y);
          if (piece.validMove(target, board))
          {
            ChessPiece captured = board.getPieceAt(target);
            // Simulate
            board.setPieceAt(original, null);
            board.setPieceAt(target, piece);
            piece.setPosition(target);

            // If not in check after this hypothetical move, not checkmate
            if (!isKingInCheck(getCurrentPlayer(), board))
            {
              // Undo
              piece.setPosition(original);
              board.setPieceAt(target, captured);
              board.setPieceAt(original, piece);
              return false;
            }
            // Undo
            piece.setPosition(original);
            board.setPieceAt(target, captured);
            board.setPieceAt(original, piece);
          }
        }
      }
    }
    return true;
  }

  /**
   * Checks for stalemate (no legal moves for current player, and king not in
   * check).
   */
  public boolean isStalemate(ChessBoard board)
  {
    // If the king is in check, it's not stalemate.
    if (isKingInCheck(getCurrentPlayer(), board))
    {
      return false;
    }
    // If any piece can move in a way that does NOT put (or leave) the king in
    // check, no stalemate.
    for (ChessPiece piece : getCurrentPlayer().getPieces())
    {
      Vector2 original = new Vector2(piece.getPosition());
      // Try every square
      for (int x = 0; x < 8; x++)
      {
        for (int y = 0; y < 8; y++)
        {
          Vector2 target = new Vector2(x, y);
          if (piece.validMove(target, board))
          {
            ChessPiece captured = board.getPieceAt(target);
            // Simulate
            board.setPieceAt(original, null);
            board.setPieceAt(target, piece);
            piece.setPosition(target);

            // If not in check, then it's not stalemate
            if (!isKingInCheck(getCurrentPlayer(), board))
            {
              // Undo
              piece.setPosition(original);
              board.setPieceAt(target, captured);
              board.setPieceAt(original, piece);
              return false;
            }
            // Undo
            piece.setPosition(original);
            board.setPieceAt(target, captured);
            board.setPieceAt(original, piece);
          }
        }
      }
    }
    return true;
  }

  /**
   * Checks if the player's king is in check.
   */
  private boolean isKingInCheck(Player player, ChessBoard board)
  {
    // Find the king
    ChessPiece king = null;
    for (ChessPiece piece : player.getPieces())
    {
      if (piece.getType() == PieceType.KING)
      {
        king = piece;
        break;
      }
    }
    // If somehow no king found, treat as not in check
    if (king == null)
    {
      return false;
    }
    Vector2 kingPos = king.getPosition();

    // Get opponent
    Player opponent = (player == player1) ? player2 : player1;

    // If any opponent piece can move to king's position, king is in check
    for (ChessPiece enemy : opponent.getPieces())
    {
      if (enemy.validMove(kingPos, board))
      {
        return true;
      }
    }
    return false;
  }

  /**
   * Player chooses to forfeit.
   */
  public void playerForfeit(Player player)
  {
    // Update status to reflect the forfeit
    setGameStatus(player.forfeitGame());
    // Let startGame() proceed
    countDownLatch.countDown();
  }

  /**
   * Runnable triggered if a player's timer runs out.
   */
  private class playerTimeUp implements Runnable
  {
    @Override
    public void run()
    {
      // Current player's clock ran out => time-based loss
      setGameStatus(getCurrentPlayer().timeUp());
      countDownLatch.countDown();
    }
  }

  /**
   * Returns the player who is not the current one.
   */
  public Player getOpponent()
  {
    if (currentPlayer == players.get(0))
    {
      return players.get(1);
    } else
    {
      return players.get(0);
    }
  }

  /**
   * Runs the game until it ends, returning the final result (GameStatus).
   */
  public GameStatus startGame() throws InterruptedException
  {
    // Mark as in progress
    setGameStatus(GameStatus.IN_PROGRESS);

    // Start timer for the player who goes first
    getCurrentPlayer().timer.start(new playerTimeUp());

    // Wait until the latch is released (game ends by checkmate, forfeit, time,
    // etc.)
    countDownLatch.await();

    // Game ended. Stop the current player's timer
    getCurrentPlayer().timer.stop();
    return getGameStatus();
  }
}
