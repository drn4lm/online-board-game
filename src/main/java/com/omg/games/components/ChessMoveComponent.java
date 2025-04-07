package com.omg.games.components;

import com.omg.gameframework.AbstractGameComponent;
import com.omg.gameframework.GameFramework;
import com.omg.network.MessageHandler;
import com.omg.network.TransmitMode;
import com.omg.games.chess.ChessGame;
import com.omg.games.chess.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/*
 * @version 1.0.0
 */
public class ChessMoveComponent extends AbstractGameComponent {

  private ChessGame chessGame;

  public ChessMoveComponent(GameFramework gameFramework, ChessGame chessGame) {
    super(gameFramework);
    this.chessGame = chessGame;
    setUpdateRateMilliseconds(512);
  }

  @Override
  public void update() {
  }

  // Method to send a chess move to the server
  public void sendMoveToServer(String playerName, String move) {
    Map<String, Object> message = new HashMap<>();
    message.put("action", "move");
    message.put("player", playerName);
    message.put("move", move); // Send the move in standard chess notation

    CompletableFuture<Map<String, Object>> response = getGameFramework().getGameClient().sendMessageToServer(message, TransmitMode.RELIABLE);
    response.thenAccept(res -> {
      // The response will be handled by the @MessageHandler method on the client side
      // same as the method below, zunaira can look at it
    });
  }

  // Method to send a forfeit action to the server
  public void sendForfeitToServer(String playerName) {
    Map<String, Object> message = new HashMap<>();
    message.put("action", "forfeit");
    message.put("player", playerName);

    CompletableFuture<Map<String, Object>> response = getGameFramework().getGameClient().sendMessageToServer(message, TransmitMode.RELIABLE);
    response.thenAccept(res -> {
      // The response will be handled by the @MessageHandler method on the client side
      // for some reason send message to server isnt server and im a bit confused, zunaira can take a look at it

    });
  }

  // Message handler for "move" response
  @MessageHandler("move")
  public void handleMoveResponse(Map<String, Object> content) {
    if ("success".equals(content.get("status"))) {
      showSuccessMessage("Move successful! It's now " + getNextPlayer().getName() + "'s turn.");
      refreshBoard();
    } else {
      showErrorMessage("Invalid move! Please try again.");
    }
  }

  // Message handler for "forfeit" response
  @MessageHandler("forfeit")
  public void handleForfeitResponse(Map<String, Object> content) {
    if ("success".equals(content.get("status"))) {
      showForfeitMessage("Player has forfeited the game.");
      updateGameState();
    } else {
      showErrorMessage("Error processing forfeit! Please try again.");
    }
  }


  private void showSuccessMessage(String message) {
    // this is a placeholder for UI success message
    System.out.println(message);
  }

  private void showErrorMessage(String message) {
    // this is a placeholder for UI error message
    System.out.println("ERROR: " + message);
  }

  private void showForfeitMessage(String message) {
    // this is a placeholder for UI forfeit message
    System.out.println(message);
  }

  private void refreshBoard() {
    // here we can add logic to refresh the chess board UI after the move is successful
    System.out.println("Refreshing the board...");
  }

  private void updateGameState() {
    // here we can add logic to update the game state after forfeit
    System.out.println("Game state updated after forfeit.");
  }

  // Method to switch players and get the next player
  private Player getNextPlayer() {
    chessGame.switchPlayer();       // Switch the current player
    return chessGame.getPlayer();   // Return the next player after switching
  }
}
