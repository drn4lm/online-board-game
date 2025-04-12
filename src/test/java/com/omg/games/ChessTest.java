package com.omg.games;

import com.omg.gameframework.GameTimer;
import com.omg.games.chess.*;
import com.omg.games.chess.Vector2;
import com.omg.log.Log;
import com.omg.types.Result;
import com.omg.types.Result.ResultException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;

public class ChessTest
{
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
      } catch (InterruptedException e)
      {
        throw new RuntimeException(e);
      }
    }
  }

  private ChessGame game;

  @BeforeEach
  public void setup() throws InterruptedException
  {
    // 20-second timer for both players
    game = new ChessGame(1, "Alice", 2, "Bob", 20);
    GameTimer startGameTimer = new GameTimer(1);
    startGameTimer.start(new startGameInstance());
    Thread.sleep(2000);
  }

  private Player getWhitePlayer()
  {
    return (game.getCurrentPlayer().getColor() == PieceColor.WHITE) ? game.getCurrentPlayer() : game.getOpponent();
  }

  private Player getBlackPlayer()
  {
    return (game.getCurrentPlayer().getColor() == PieceColor.BLACK) ? game.getCurrentPlayer() : game.getOpponent();
  }

  @Test
  public void testInitialBoard()
  {
    ChessBoard board = game.getBoard();
    assertNotNull(board);
    for (int x = 0; x < 8; x++)
    {
      // White pawns
      ChessPiece wp = board.getPieceAt(new Vector2(x, 1));
      assertNotNull(wp);
      assertEquals(PieceType.PAWN, wp.getType());
      assertEquals(PieceColor.WHITE, wp.getColor());
      // Black pawns
      ChessPiece bp = board.getPieceAt(new Vector2(x, 6));
      assertNotNull(bp);
      assertEquals(PieceType.PAWN, bp.getType());
      assertEquals(PieceColor.BLACK, bp.getColor());
    }
    assertEquals(PieceColor.WHITE, game.getCurrentPlayer().getColor());
  }

  @Test
  public void testWhitePawnMoveOneStep()
  {
    ChessBoard   board = game.getBoard();
    Result<Void> r     = game.movePiece(new Vector2(0, 1), new Vector2(0, 2));
    assertTrue(r.succeeded());
    assertNull(board.getPieceAt(new Vector2(0, 1)));
    assertNotNull(board.getPieceAt(new Vector2(0, 2)));
    assertEquals(PieceColor.BLACK, game.getCurrentPlayer().getColor());
  }

  @Test
  public void testCannotMoveOpponentPiece()
  {
    Result<Void> r = game.movePiece(new Vector2(0, 6), new Vector2(0, 5));
    assertTrue(r.failed());
    assertTrue(r.getErrorMessage().contains("does not belong"));
  }

  @Test
  public void testCapture()
  {
    ChessBoard board = game.getBoard();
    // White pawn e2->e4
    game.movePiece(new Vector2(4, 1), new Vector2(4, 3));
    // Black pawn d7->d5
    game.movePiece(new Vector2(3, 6), new Vector2(3, 4));
    // White pawn e4->d5
    Result<Void> capture = game.movePiece(new Vector2(4, 3), new Vector2(3, 4));
    assertTrue(capture.succeeded());
    assertNull(board.getPieceAt(new Vector2(4, 3)));
    assertNotNull(board.getPieceAt(new Vector2(3, 4)));
  }

  @Test
  public void testLeaveOwnKingInCheckFails() throws ResultException
  {
    // White: d4
    game.movePiece(new Vector2(3, 1), new Vector2(3, 3)).assertSuccess("d4 not successful");
    // Black: e5
    game.movePiece(new Vector2(4, 6), new Vector2(4, 4)).assertSuccess("e5 not successful");
    // White: e4
    game.movePiece(new Vector2(4, 1), new Vector2(4, 3)).assertSuccess("e4 not successful");
    // Black: Bb4+
    Result<Void> blackMove = game.movePiece(new Vector2(5, 7), new Vector2(1, 3));
    assertTrue(blackMove.succeeded());
    // White tries an irrelevant pawn move
    Result<Void> whiteFail = game.movePiece(new Vector2(7, 1), new Vector2(7, 2));
    assertTrue(whiteFail.failed());
    assertTrue(whiteFail.getErrorMessage().contains("king in check"));
  }

  @Test
  public void testCheckmate()
  {
    // 1. White: e4 (King's Pawn opening)
    Result<Void> move1 = game.movePiece(new Vector2(4, 1), new Vector2(4, 3));
    assertTrue(move1.succeeded(), "First move (e4) failed");

    // 1. Black: e5 (Symmetric response)
    Result<Void> move2 = game.movePiece(new Vector2(4, 6), new Vector2(4, 4));
    assertTrue(move2.succeeded(), "Black's first move (e5) failed");

    // 2. White: Qh5 (Queen out early)
    Result<Void> move3 = game.movePiece(new Vector2(3, 0), new Vector2(7, 4));
    assertTrue(move3.succeeded(), "White Queen move (Qh5) failed");

    // 2. Black: Nc6 (Knight development)
    Result<Void> move4 = game.movePiece(new Vector2(1, 7), new Vector2(2, 5));
    assertTrue(move4.succeeded(), "Black Knight move (Nc6) failed");

    // 3. White: Bc4 (Bishop development)
    Result<Void> move5 = game.movePiece(new Vector2(5, 0), new Vector2(2, 3));
    assertTrue(move5.succeeded(), "White Bishop move (Bc4) failed");

    // 3. Black: Nf6?? (Blunder)
    Result<Void> move6 = game.movePiece(new Vector2(6, 7), new Vector2(5, 5));
    assertTrue(move6.succeeded(), "Black Knight move (Nf6) failed");

    // 4. White: Qxf7# (Checkmate)
    Result<Void> checkmate = game.movePiece(new Vector2(7, 4), new Vector2(5, 6));
    assertTrue(checkmate.succeeded(), "Checkmate move failed");

    Log.info(game.getBoard().toString());

    // Verify the game is over
    GameStatus status = game.getGameStatus();
    assertEquals(GameStatus.BLACK_CHECKMATE, status, "Game should be in checkmate state");
  }

  @Test
  public void testForfeit()
  {
    Player white = getWhitePlayer();
    game.playerForfeit(white);
    GameStatus s = game.getGameStatus();
    assertTrue(s == GameStatus.WHITE_FORFEIT || s == GameStatus.BLACK_FORFEIT);
  }

  @Test
  public void testTimeUp()
  {
    game.new playerTimeUp().run(); // forcibly trigger
    GameStatus s = game.getGameStatus();
    assertTrue(s == GameStatus.WHITE_TIME_UP || s == GameStatus.BLACK_TIME_UP);
  }

  @Test
  public void testEnPassant()
  {
    ChessBoard board = game.getBoard();

    // 1. White: e4 (Advance pawn two squares)
    Result<Void> move1 = game.movePiece(new Vector2(4, 1), new Vector2(4, 3));
    assertTrue(move1.succeeded(), "First move (e4) failed");

    // 1. Black: Nf6 (Non-pawn move)
    Result<Void> move2 = game.movePiece(new Vector2(6, 7), new Vector2(5, 5));
    assertTrue(move2.succeeded(), "Black's knight move failed");

    // 2. White: e5 (Advance pawn again)
    Result<Void> move3 = game.movePiece(new Vector2(4, 3), new Vector2(4, 4));
    assertTrue(move3.succeeded(), "White pawn advance failed");

    // 2. Black: d5 (Adjacent pawn moves two squares)
    Result<Void> move4 = game.movePiece(new Vector2(3, 6), new Vector2(3, 4));
    assertTrue(move4.succeeded(), "Black pawn advance failed");

    // 3. White: exd6 (En passant capture)
    Result<Void> enPassant = game.movePiece(new Vector2(4, 4), new Vector2(3, 5));
    assertTrue(enPassant.succeeded(), "En passant capture failed");

    // Verify the capturing pawn is at the correct position
    ChessPiece capturingPawn = board.getPieceAt(new Vector2(3, 5));
    assertNotNull(capturingPawn, "Capturing pawn should be present");
    assertEquals(PieceType.PAWN, capturingPawn.getType(), "Piece should be a pawn");
    assertEquals(PieceColor.WHITE, capturingPawn.getColor(), "Piece should be white");

    // Verify the captured pawn is gone
    ChessPiece capturedPawn = board.getPieceAt(new Vector2(3, 4));
    assertNull(capturedPawn, "Captured pawn should be removed");

    // Verify the original position is empty
    ChessPiece pieceAtOriginalPosition = board.getPieceAt(new Vector2(4, 4));
    assertNull(pieceAtOriginalPosition, "Original position should be empty");
  }

  @Test
  public void testStalemateCheck()
  {
    boolean stalemate = game.isStalemate();
    assertFalse(stalemate);
  }
}
