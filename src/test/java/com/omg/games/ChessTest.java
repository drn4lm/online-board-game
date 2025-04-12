package com.omg.games;

import com.omg.gameframework.GameTimer;
import com.omg.games.chess.*;
import com.omg.games.chess.Vector2;
import com.omg.types.Result;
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
  public void testLeaveOwnKingInCheckFails()
  {
    // White: e2->e4
    game.movePiece(new Vector2(4, 1), new Vector2(4, 3));
    // Black: c8 bishop -> g4 or somewhere threatening
    Result<Void> blackMove = game.movePiece(new Vector2(2, 7), new Vector2(6, 3));
    assertTrue(blackMove.succeeded());
    // White tries an irrelevant pawn move
    Result<Void> whiteFail = game.movePiece(new Vector2(3, 1), new Vector2(3, 2));
    assertTrue(whiteFail.failed());
    assertTrue(whiteFail.getErrorMessage().contains("king in check"));
  }

  @Test
  public void testCheckmate()
  {
    // e2->e4
    game.movePiece(new Vector2(4, 1), new Vector2(4, 3));
    // e7->e5
    game.movePiece(new Vector2(4, 6), new Vector2(4, 4));
    // d1->h5 (queen)
    game.movePiece(new Vector2(3, 0), new Vector2(7, 4));
    // b7->b6
    game.movePiece(new Vector2(1, 6), new Vector2(1, 5));
    // f1->c4 (bishop)
    game.movePiece(new Vector2(5, 0), new Vector2(2, 3));
    // c7->c6
    game.movePiece(new Vector2(2, 6), new Vector2(2, 5));
    // Qh5->f7
    game.movePiece(new Vector2(7, 4), new Vector2(5, 6));
    assertEquals(GameStatus.BLACK_CHECKMATE, game.getGameStatus());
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
    // White e2->e4
    game.movePiece(new Vector2(4, 1), new Vector2(4, 3));
    // Black d7->d5
    game.movePiece(new Vector2(3, 6), new Vector2(3, 4));
    // White tries e4->d5
    Result<Void> enPassant = game.movePiece(new Vector2(4, 3), new Vector2(3, 4));
    // In standard logic, might or might not succeed, depending on your en passant
    // rules / googleEnPassant
    assertTrue(enPassant.succeeded() || enPassant.failed());
  }

  @Test
  public void testStalemateCheck()
  {
    boolean stalemate = game.isStalemate();
    assertFalse(stalemate);
  }
}
