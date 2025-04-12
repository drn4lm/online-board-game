package com.omg.games.chess;

import com.omg.games.Vector2;

public class Rook extends ChessPiece
{

  public Rook(PieceColor color, Vector2 position)
  {
    this.type     = PieceType.ROOK;
    this.color    = color;
    this.position = position;
  }

  @Override
  public boolean validMove(Vector2 newPosition, ChessBoard board)
  {
    // Check board bounds
    if (!board.isWithinBounds(newPosition))
    {
      return false;
    }

    int startX  = this.position.getX();
    int startY  = this.position.getY();
    int targetX = newPosition.getX();
    int targetY = newPosition.getY();

    // Check that the rook moves vertically or horizontally (not staying in
    // place)
    int     dx               = targetX - startX;
    int     dy               = targetY - startY;
    boolean isVerticalMove   = (dx == 0 && dy != 0);
    boolean isHorizontalMove = (dy == 0 && dx != 0);

    if (!isVerticalMove && !isHorizontalMove)
    {
      return false;
    }

    // Determine stepX and stepY for recursion
    int stepX = 0;
    int stepY = 0;

    // For vertical move, x is constant, y changes
    if (isVerticalMove)
    {
      stepY = (dy > 0) ? 1 : -1;
    }
    // For horizontal move, y is constant, x changes
    else if (isHorizontalMove)
    {
      stepX = (dx > 0) ? 1 : -1;
    }

    // The distance is either the difference in x or y
    int distance = Math.max(Math.abs(dx), Math.abs(dy)); // one of these is zero, so max is fine

    // Recursively check all intermediate squares (distance - 1).
    // The final square can be occupied by an opponent piece.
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
