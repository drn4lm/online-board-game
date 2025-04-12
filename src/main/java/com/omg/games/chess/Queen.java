package com.omg.games.chess;

import com.omg.games.Vector2;

public class Queen extends ChessPiece
{

  public Queen(PieceColor color, Vector2 position)
  {
    this.type     = PieceType.QUEEN;
    this.color    = color;
    this.position = position;
  }

  @Override
  public boolean validMove(Vector2 newPosition, ChessBoard board)
  {
    // 1. Check if the new position is on the board
    if (!board.isWithinBounds(newPosition))
    {
      return false;
    }

    int startX  = this.position.getX();
    int startY  = this.position.getY();
    int targetX = newPosition.getX();
    int targetY = newPosition.getY();

    // Differences for x and y
    int dx = targetX - startX;
    int dy = targetY - startY;

    // 2. Check if it's a rook-like (straight) or bishop-like (diagonal) move
    boolean isRookLike   = (dx == 0 || dy == 0);
    boolean isBishopLike = (Math.abs(dx) == Math.abs(dy) && dx != 0);

    if (!isRookLike && !isBishopLike)
    {
      return false;
    }

    // 3. Determine the step for x and y
    int stepX = 0, stepY = 0;

    if (isRookLike)
    {
      // Vertical move
      if (dx != 0)
      {
        stepX = (dx > 0) ? 1 : -1;
      }
      // Horizontal move
      if (dy != 0)
      {
        stepY = (dy > 0) ? 1 : -1;
      }
    } else if (isBishopLike)
    {
      stepX = (dx > 0) ? 1 : -1;
      stepY = (dy > 0) ? 1 : -1;
    }

    // Distance for the path check (only need to check intermediate squares)
    // For diagonals, dx == dy, for straights, one is zero, so max(...) works for
    // both.
    int distance = Math.max(Math.abs(dx), Math.abs(dy));

    // Recursively check all intermediate squares (distance - 1).
    // The final square is allowed to be occupied by an opponent piece.
    if (!isPathClearRecursive(this.position, stepX, stepY, distance - 1, board))
    {
      return false;
    }

    if (isFriendlyPieceAtDestination(newPosition, board))
    {
      return false;
    }

    return true;
  }
}
