package com.omg.games.chess;

import com.omg.gameframework.GameTimer;
import com.omg.types.Result;

import java.util.*;

/**
 * Class representing a player in the chess game. Each player has a name, a
 * color (black or white), and a list of chess pieces they control.
 */
public class Player
{
  final private Integer    playerID;   // Integer ID number of the player
  final private String     playerName; // Username of the player
  private PieceColor       color;      // Color assigned to the player
  private List<ChessPiece> pieces;     // List of pieces controlled by the player
  GameTimer                timer;

  /**
   * Constructor for the player class
   *
   * @param playerID           - The Integer ID number of the player
   * @param playerName         - Username of the player
   * @param color              - Colour of the player
   * @param timeLimitInSeconds - the amount of time that the player has to make
   *                           all of their moves
   */
  protected Player(int playerID, String playerName, PieceColor color, int timeLimitInSeconds)
  {
    this.playerID   = playerID;
    this.playerName = playerName;
    this.color      = color;
    timer           = new GameTimer(timeLimitInSeconds);
  }

  /**
   * Gets the name of the player.
   * 
   * @return the player's name
   */
  public String getName()
  {
    return playerName;
  }

  /**
   * Gets the color of the player.
   * 
   * @return the player's color
   */
  public PieceColor getColor()
  {
    return color;
  }

  /**
   * Sets the color of the player.
   * 
   * @param color the color to assign
   */
  public void setColor(PieceColor color)
  {
    this.color = color;
  }

  /**
   * Gets the list of pieces the player controls.
   * 
   * @return a list of chess pieces
   */
  public List<ChessPiece> getPieces()
  {
    return pieces;
  }

  /**
   * Sets the list of pieces the player controls.
   * 
   * @param pieces the list of pieces to assign
   */
  public void setPieces(List<ChessPiece> pieces)
  {
    this.pieces = pieces;
  }

  /**
   * Attempts to move a piece from the given source to destination using the game
   * logic. This method is intended to be called via the GUI.
   *
   * @param from  the source position
   * @param to    the destination position
   * @param game  the current chess game instance
   * @param board the chess board instance
   * @return result of the success of the move
   */
  public Result<Void> makeMove(Vector2 from, Vector2 to, ChessGame game, ChessBoard board)
  {
    return game.movePiece(from, to, board);
  }

  /**
   * Removes a captured piece from the player's list.
   * 
   * @param piece the piece to remove
   */
  public void removePiece(ChessPiece piece)
  {
    pieces.remove(piece);
  }

  /**
   * End the game and give the forfeiting player a loss
   *
   * @return GameStatus.WHITE_FORFEIT if red forfeited, GameStatus.BLACK_FORFEIT
   *         otherwise
   */
  protected GameStatus forfeitGame()
  {
    if (getColor() == PieceColor.BLACK)
    {
      return GameStatus.BLACK_FORFEIT;
    } else
    {
      return GameStatus.WHITE_FORFEIT;
    }
  }

  /**
   * Set the game status to give the player who ran out of time a loss
   *
   * @return BLACK_TIME_UP if black player ran out of time, WHITE_TIME_UP
   *         otherwise
   */
  protected GameStatus timeUp()
  {
    if (getColor() == PieceColor.BLACK)
    {
      return GameStatus.BLACK_TIME_UP;
    } else
    {
      return GameStatus.WHITE_TIME_UP;
    }
  }
}
