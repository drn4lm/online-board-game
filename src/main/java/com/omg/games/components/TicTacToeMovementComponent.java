package com.omg.games.components;

import com.omg.gameframework.AbstractGameComponent;
import com.omg.gameframework.GameFramework;
import com.omg.network.MessageHandler;
import com.omg.network.TransmitMode;
import com.omg.games.tictactoe.TicTacToeGame;
import com.omg.games.tictactoe.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/*
 * @version 1.0.0
 */
public class TicTacToeMovementComponent extends AbstractGameComponent {

  private TicTacToeGame ticTacToeGame;

  public TicTacToeMovementComponent(GameFramework gameFramework, TicTacToeGame ticTacToeGame) {
    super(gameFramework);
    this.ticTacToeGame = ticTacToeGame;
    setUpdateRateMilliseconds(512);
  }

  @Override
  public void update() {
    // Update logic for TicTacToe, if needed.
  }

  // Method to send a TicTacToe move to the server
  public void sendMoveToServer(String playerName, String move) {
    Map<String, Object> message = new HashMap<>();
    message.put("action", "move");
    message.put("player", playerName);
    message.put("move", move); // Send the move (could be a grid position)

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
    // Placeholder for UI refresh logic for TicTacToe
    System.out.println("Refreshing the TicTacToe board...");
  }

  private void updateGameState() {
    // Placeholder for updating game state after forfeit
    System.out.println("Game state updated after forfeit.");
  }

  // Method to switch players and get the next player
  private Player getNextPlayer() {
    ticTacToeGame.switchPlayer();  // Switch the current player
    return ticTacToeGame.getPlayer();  // Return the next player after switching
  }
}
