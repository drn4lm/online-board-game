package com.omg.games.chess;

import com.omg.games.Vector2;

public class Bishop extends ChessPiece
{

  public Bishop(PieceColor color, Vector2 position)
  {
    this.type     = PieceType.BISHOP;
    this.color    = color;
    this.position = position;
  }

  @Override
  public boolean validMove(Vector2 newPosition, ChessBoard board)
  {
    // Check if the new position is within board bounds
    if (!board.isWithinBounds(newPosition))
    {
      return false;
    }

    int startX  = this.position.getX();
    int startY  = this.position.getY();
    int targetX = newPosition.getX();
    int targetY = newPosition.getY();

    // Check for diagonal movement
    int dx = Math.abs(targetX - startX);
    int dy = Math.abs(targetY - startY);
    if (dx != dy || dx == 0)
    {
      return false;
    }

    // Determine direction of movement (each step in X/Y)
    int stepX = (targetX > startX) ? 1 : -1;
    int stepY = (targetY > startY) ? 1 : -1;

    /*
     * Recursively check all squares between the current and target (excluding the
     * final square, because it might be occupied by an opponent piece we can
     * capture). If any piece exists in those in-between squares, the path is
     * blocked.
     */
    if (!isPathClearRecursive(this.position, stepX, stepY, dx - 1, board))
    {
      return false;
    }

    // 5. Finally, check if there's a piece at the target of the same color
    ChessPiece pieceAtDestination = board.getPieceAt(newPosition);
    if (pieceAtDestination != null && pieceAtDestination.getColor() == this.color)
    {
      return false;
    }

    // If we pass all checks, it’s a valid move
    return true;
  }
}
