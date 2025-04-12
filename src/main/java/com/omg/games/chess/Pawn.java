package com.omg.games.chess;

import java.util.Optional;

import com.omg.games.Vector2;
import com.omg.types.Result;

public class Pawn extends ChessPiece
{

  // Reference to a pawn that can be captured en passant by this pawn
  private Optional<Pawn> googleEnPassant;

  // Track if this pawn has moved (affects two-square initial move)
  private boolean hasMoved;

  // Whether this pawn can currently be captured en passant
  private boolean enPassantable;

  public Pawn(PieceType type, PieceColor color, Vector2 position)
  {
    this.type            = type;
    this.color           = color;
    this.position        = position;
    this.googleEnPassant = Optional.empty();
  }

  /**
   * Attempt to set a pawn as en-passantable by this pawn. Conditions: - Pawns
   * must be on same rank (same Y), adjacent files (X differs by 1). - Different
   * colors.
   */
  public Result<Void> setGoogleEnPassantable(Pawn other)
  {
    int dx = Math.abs(position.getX() - other.getPosition().getX());
    int dy = Math.abs(position.getY() - other.getPosition().getY());
    if (dy != 0)
    {
      return Result.failure("Pawns must be on the same rank (Y).");
    }
    if (dx != 1)
    {
      return Result.failure("Pawns must be in adjacent files (X).");
    }
    if (other.getColor() == getColor())
    {
      return Result.failure("Pawns must have different colors.");
    }
    googleEnPassant = Optional.of(other);
    return Result.success();
  }

  @Override
  public boolean validMove(Vector2 newPosition, ChessBoard board)
  {
    // Check bounds
    if (!board.isWithinBounds(newPosition))
    {
      return false;
    }

    int startX  = this.position.getX();
    int startY  = this.position.getY();
    int targetX = newPosition.getX();
    int targetY = newPosition.getY();

    int dx = targetX - startX;
    int dy = targetY - startY;

    // White pawns move upwards (positive Y)
    if (getColor() == PieceColor.WHITE)
    {
      // a) One step forward: must be empty
      if (dx == 0 && dy == 1)
      {
        if (board.getPieceAt(newPosition) == null)
        {
          return true;
        }
        return false;
      }

      // b) Two steps forward on first move: both squares must be empty
      if (dx == 0 && dy == 2 && !hasMoved)
      {
        Vector2 squareInBetween = new Vector2(startX, startY + 1);
        if (board.getPieceAt(squareInBetween) != null)
        {
          return false;
        }
        if (board.getPieceAt(newPosition) != null)
        {
          return false;
        }
        return true;
      }

      // c) Diagonal capture (including en passant)
      if (Math.abs(dx) == 1 && dy == 1)
      {
        ChessPiece pieceAtDestination = board.getPieceAt(newPosition);

        // Normal diagonal capture (opponent's piece is there)
        if (pieceAtDestination != null && pieceAtDestination.getColor() != this.color)
        {
          return true;
        }

        // En passant capture: destination is empty, but googleEnPassant pawn
        // is on the adjacent square we just passed.
        if (pieceAtDestination == null && googleEnPassant.isPresent())
        {
          Pawn candidate = googleEnPassant.get();
          // For White, the enPassant pawn should be one rank behind newPosition (same X)
          // i.e. if newPosition is (x, y+1), the enPassant pawn is at (x, y)
          if (candidate.getPosition().getX() == targetX && candidate.getPosition().getY() == startY)
          {
            return true;
          }
        }
      }
    } else
    {
      // Black pawns move downwards (negative Y)
      // a) One step forward: must be empty
      if (dx == 0 && dy == -1)
      {
        if (board.getPieceAt(newPosition) == null)
        {
          return true;
        }
        return false;
      }

      // b) Two steps forward on first move: both squares must be empty
      if (dx == 0 && dy == -2 && !hasMoved)
      {
        Vector2 squareInBetween = new Vector2(startX, startY - 1);
        if (board.getPieceAt(squareInBetween) != null)
        {
          return false;
        }
        if (board.getPieceAt(newPosition) != null)
        {
          return false;
        }
        return true;
      }

      // c) Diagonal capture (including en passant)
      if (Math.abs(dx) == 1 && dy == -1)
      {
        ChessPiece pieceAtDestination = board.getPieceAt(newPosition);

        // Normal diagonal capture
        if (pieceAtDestination != null && pieceAtDestination.getColor() != this.color)
        {
          return true;
        }

        // En passant capture
        if (pieceAtDestination == null && googleEnPassant.isPresent())
        {
          Pawn candidate = googleEnPassant.get();
          // For Black, the enPassant pawn should be one rank behind newPosition
          // i.e. if newPosition is (x, y-1), then the enPassant pawn is at (x, y)
          if (candidate.getPosition().getX() == targetX && candidate.getPosition().getY() == startY)
          {
            return true;
          }
        }
      }
    }

    return false;
  }

  @Override
  public Result<Void> move(Vector2 newPosition, ChessBoard board)
  {
    if (!validMove(newPosition, board))
    {
      return Result.failure("Not a valid move for Pawn.");
    }

    // Determine if the pawn moved two squares => becomes enPassantable
    int dy = newPosition.getY() - this.position.getY();
    if (Math.abs(dy) == 2)
    {
      enPassantable = true;

      // Identify this pawn's new position (which is en-passantable)
      int newX = newPosition.getX();
      int newY = newPosition.getY();

      // Check the squares immediately to the left (x-1) and right (x+1),
      // provided they're on the board, to see if there's an enemy pawn.
      // If so, that pawn can potentially capture this one en passant.

      // Left
      if (newX - 1 >= 0)
      {
        ChessPiece leftPiece = board.getPieceAt(new Vector2(newX - 1, newY));
        if (leftPiece instanceof Pawn && leftPiece.getColor() != this.color)
        {
          Pawn adjacentPawn = (Pawn) leftPiece;
          // Try to set this pawn as "en passant capturable" from the adjacent pawn's
          // perspective
          adjacentPawn.setGoogleEnPassantable(this);
        }
      }

      // Right
      if (newX + 1 < 8)
      {
        ChessPiece rightPiece = board.getPieceAt(new Vector2(newX + 1, newY));
        if (rightPiece instanceof Pawn && rightPiece.getColor() != this.color)
        {
          Pawn adjacentPawn = (Pawn) rightPiece;
          adjacentPawn.setGoogleEnPassantable(this);
        }
      }
    } else
    {
      enPassantable = false;
    }

    // If capturing en passant, remove the captured pawn
    if (Math.abs(newPosition.getX() - this.position.getX()) == 1 && board.getPieceAt(newPosition) == null && googleEnPassant.isPresent())
    {
      // The en-passant victim is behind newPosition in rank
      Pawn victim = googleEnPassant.get();
      // Remove from board if it’s indeed the correct square
      board.setPieceAt(victim.getPosition(), null);
    }

    // Update position
    this.position.set(newPosition);
    hasMoved = true;

    // Clear en-passant target (since we've just moved)
    googleEnPassant = Optional.empty();

    return Result.success();
  }

  public boolean getEnPassantable()
  {
    return enPassantable;
  }

  public Optional<Pawn> getGoogleEnPassant()
  {
    return googleEnPassant;
  }
}
