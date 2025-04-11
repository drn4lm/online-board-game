package com.omg.games.components;

import com.omg.gameframework.AbstractGameComponent;
import com.omg.gameframework.GameFramework;
import com.omg.games.tictactoe.Board;
import com.omg.games.tictactoe.Move;
import com.omg.games.tictactoe.Player;
import com.omg.log.Log;
import com.omg.network.GameClient;
import com.omg.network.HandlerComponent;
import com.omg.network.MessageHandler;
import com.omg.network.TransmitMode;
import com.omg.serviceprovider.GameClientService;
import com.omg.serviceprovider.ServiceProvider;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/*
 * @version 1.0.0
 */
@HandlerComponent
public class TicTacToeMovementComponent extends AbstractGameComponent
{
  private Board m_Board;

  public TicTacToeMovementComponent(GameFramework gameFramework, Board board)
  {
    super(gameFramework);

    m_Board = board;

    setUpdateRateMilliseconds(512); // Update every 512 ms (this rate may be adjusted)
  }

  @Override
  public void update()
  {
    // Future updates can be handled here
  }

  // Handle the move made by the player
  public boolean handleMove(Player player)
  {
    Move move = player.makeMove();
    if (isValidMove(move))
    {
      m_Board.markCell(move);  // Mark the move on the board
      return true;  // Move was successful
    }
    return false;  // Invalid move
  }

  // Validate if the move is within bounds and the cell is empty
  public boolean isValidMove(Move move)
  {
    int iRow    = move.getRow();
    int iColumn = move.getCol();

    if (iRow < 0 || iRow >= 3 || iColumn < 0 || iColumn >= 3)  // Check if within board bounds
    {
      return false;
    }

    return m_Board.getCell(iRow, iColumn).isEmpty();  // Check if the cell is empty
  }

  //  sendMove to server
  public void sendMove(int row, int col, char symbol) {
    Optional<GameClient> gameClient = ServiceProvider.getInstance()
      .getService(GameClientService.class)
      .getGameClient();

    if (gameClient.isEmpty()) {
      Log.error("GameClient not available.");
      return;
    }

    Map<String, Object> content = new HashMap<>();
    content.put("row", row);
    content.put("col", col);
    content.put("symbol", String.valueOf(symbol));

    gameClient.get().sendMessage(content.toString(), Optional.of("TICTACTOE_MOVE"), TransmitMode.RELIABLE);
    Log.info("Sent move to server: " + content);
  }

  // Server-side handler
  @MessageHandler("TICTACTOE_MOVE")
  public static Map<String, Object> handleMoveMessage(Map<String, Object> content) {
    Map<String, Object> result = new HashMap<>();

    if (!content.containsKey("row") || !content.containsKey("col") || !content.containsKey("symbol")) {
      result.put("status", "INVALID");
      result.put("message", "Missing row, col, or symbol.");
      return result;
    }

    Object rowObj = content.get("row");
    Object colObj = content.get("col");
    Object symbolObj = content.get("symbol");

    int row = (Integer) rowObj;
    int col = (Integer) colObj;
    String symbol = (String) symbolObj;

    Log.info("Server received move: " + row + ", " + col + ", " + symbol);

    result.put("status", "VALID_MOVE");
    result.put("row", row);
    result.put("col", col);
    result.put("symbol", symbol);
    result.put("gameState", "IN_PROGRESS");

    return result;
  }
}

