package com.omg.games;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.omg.games.chess.Bishop;
import com.omg.games.chess.ChessBoard;
import com.omg.games.chess.ChessGame;
import com.omg.games.chess.Direction;
import com.omg.games.chess.GameStatus;
import com.omg.games.chess.King;
import com.omg.games.chess.Knight;
import com.omg.games.chess.Pawn;
import com.omg.games.chess.PieceColor;
import com.omg.games.chess.PieceType;
import com.omg.games.chess.Player;
import com.omg.games.chess.Queen;
import com.omg.games.chess.Rook;
import com.omg.games.chess.Vector2;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

public class ChessTest {
  private ChessGame  game;
  private ChessBoard board;


// this is the test cases for the chess game. Hopefully it covers all the bases needed for testingsmall comm


  @BeforeEach
  public void setup() {
    game = new ChessGame();
    game.initializeGame();
    board = new ChessBoard();
    board.setBoard();
  }

  @Test
  public void testStartGameStatus() {
    game.startGame();
    assertEquals(GameStatus.IN_PROGRESS, game.getGameStatus());
  }

  @Test
  public void testSwitchPlayer() {
    Player first = game.getPlayer();
    game.switchPlayer();
    Player second = game.getPlayer();
    assertNotEquals(first, second);
  }

  @Test
  public void testPlayerColors() {
    game.initializeGame();
    assertEquals(PieceColor.WHITE, game.getPlayer().getColor());
    game.switchPlayer();
    assertEquals(PieceColor.BLACK, game.getPlayer().getColor());
  }

  @Test
  public void testValidMoveByPawn() {
    Vector2 from = new Vector2(0, 1); // White pawn initial position
    Vector2 to = new Vector2(0, 3);   // Move two steps forward
    game.setPlayer(game.getPlayer());
    boolean result = game.movePiece(from, to, board);
    assertTrue(result);
  }

  @Test
  public void testInvalidMoveToSameColor() {
    Vector2 from = new Vector2(0, 1);
    Vector2 to = new Vector2(0, 0); // Already occupied by white rook
    boolean result = game.movePiece(from, to, board);
    assertFalse(result);
  }

  @Test
  public void testRookValidMove() {
    Rook rook = new Rook(PieceColor.WHITE, new Vector2(0, 0));
    assertTrue(rook.validMove(Direction.UP, 3));
    assertTrue(rook.move(Direction.UP, 3));
    assertEquals(3, rook.getPosition().getY());
  }

  @Test
  public void testBishopInvalidMove() {
    Bishop bishop = new Bishop(PieceColor.WHITE, new Vector2(2, 0));
    assertFalse(bishop.validMove(Direction.UP, 2));
  }

  @Test
  public void testQueenMoveDiagonalRight() {
    Queen queen = new Queen(PieceColor.BLACK, new Vector2(3, 7));
    assertTrue(queen.validMove(Direction.DIAGONAL_RIGHT, 1));
    queen.move(Direction.DIAGONAL_RIGHT, 1);
    assertEquals(4, queen.getPosition().getX());
    assertEquals(8, queen.getPosition().getY());
  }

  @Test
  public void testKingOnlyOneStep() {
    King king = new King(PieceColor.WHITE, new Vector2(4, 0));
    assertTrue(king.validMove(Direction.RIGHT, 1));
    assertFalse(king.validMove(Direction.RIGHT, 2));
  }

  @Test
  public void testKnightOnlyKnightMove() {
    Knight knight = new Knight(PieceColor.WHITE, new Vector2(1, 0));
    assertTrue(knight.validMove(Direction.KNIGHT_MOVE, 1));
    assertFalse(knight.validMove(Direction.UP, 1));
  }

  @Test
  public void testPawnInitialTwoStepMove() {
    Pawn pawn = new Pawn(PieceType.PAWN, PieceColor.WHITE, new Vector2(1, 1));
    assertTrue(pawn.validMove(Direction.UP, 2));
  }

  @Test
  public void testPlayerMakeMoveThroughGame() {
    Player  player = game.getPlayer();
    Vector2 from = new Vector2(0, 1);
    Vector2 to = new Vector2(0, 2);
    boolean result = player.makeMove(from, to, game, board);
    assertTrue(result);
  }

  @Test
  public void testVector2Position() {
    Vector2 pos = new Vector2(3, 5);
    assertEquals(3, pos.getX());
    assertEquals(5, pos.getY());
    pos.setX(6);
    pos.setY(7);
    assertEquals(6, pos.getX());
    assertEquals(7, pos.getY());
  }

  @Test
  public void testInvalidRookMove() {
    Rook rook = new Rook(PieceColor.WHITE, new Vector2(0, 0));
    assertFalse(rook.validMove(Direction.DIAGONAL_LEFT, 1));
  }

  @Test
  public void testCaptureOpponentPiece() {
    Vector2 from = new Vector2(0, 1); // White pawn
    Vector2 to   = new Vector2(0, 6); // Black pawn
    game.setPlayer(game.getPlayer()); // White
    game.getOpponent().setPieces(new ArrayList<>());
    game.getOpponent().getPieces().add(new Pawn(PieceType.PAWN, PieceColor.BLACK, new Vector2(0, 6)));
    board.setPieceAt(new Vector2(0, 6), new Pawn(PieceType.PAWN, PieceColor.BLACK, new Vector2(0, 6)));
    boolean result = game.movePiece(from, to, board);
    assertFalse(result);
  }

  @Test
  public void testKingInCheckFalse() {
    boolean inCheck = game.isCheckmate(board);
    assertFalse(inCheck);
  }

  @Test
  public void testStalemate() {
    boolean isStalemate = game.isStalemate(board);
    assertFalse(isStalemate);
  }
}
