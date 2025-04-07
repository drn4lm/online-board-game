package com.omg.games.components;

import com.omg.gameframework.AbstractGameComponent;
import com.omg.gameframework.GameFramework;
import com.omg.network.MessageHandler;
import com.omg.network.TransmitMode;
import com.omg.games.connectfour.ConnectFourGame;
import com.omg.games.connectfour.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/*
 * @version 1.0.0
 */
public class ConnectFourMoveComponent extends AbstractGameComponent {

  private ConnectFourGame connectFourGame;

  public ConnectFourMoveComponent(GameFramework gameFramework, ConnectFourGame connectFourGame) {
    super(gameFramework);
    this.connectFourGame = connectFourGame;
    setUpdateRateMilliseconds(512);
  }

  @Override
  public void update() {
    // Update logic for ConnectFour, if needed.
  }

  // Method to send a ConnectFour move to the server
  public void sendMoveToServer(String playerName, int column) {
    Map<String, Object> message = new HashMap<>();
    message.put("action", "move");
    message.put("player", playerName);
    message.put("column", column); // Send the column where the player wants to place the token

    CompletableFuture<Map<String, Object>> response = getGameFramework().getGameClient().sendMessageToServer(message, TransmitMode.RELIABLE);
    response.thenAccept(res -> {
      // The response will be handled by the @MessageHandler method on the client side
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

  // Helper methods for handling success/error messages
  private void showSuccessMessage(String message) {
    System.out.println(message);
  }

  private void showErrorMessage(String message) {
    System.out.println("ERROR: " + message);
  }

  private void showForfeitMessage(String message) {
    System.out.println(message);
  }

  private void refreshBoard() {
    // Placeholder for UI refresh logic for ConnectFour
    System.out.println("Refreshing the ConnectFour board...");
  }

  private void updateGameState() {
    // Placeholder for updating game state after forfeit
    System.out.println("Game state updated after forfeit.");
  }

  // Method to switch players and get the next player
  private Player getNextPlayer() {
    connectFourGame.switchPlayer();  // Switch the current player
    return connectFourGame.getPlayer();  // Return the next player after switching
  }
}
