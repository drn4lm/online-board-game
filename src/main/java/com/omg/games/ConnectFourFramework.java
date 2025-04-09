package com.omg.games;

import com.omg.gameframework.GameFramework;
import com.omg.games.components.ChatComponent;
import com.omg.games.components.LeaderboardComponent;
import com.omg.games.connectfour.ConnectFourBoard;
import com.omg.games.connectfour.ConnectFourGame;
import com.omg.games.connectfour.Player;
import com.omg.network.GameClient;
import com.omg.network.MessageHandler;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class ConnectFourFramework extends GameFramework {

  private ConnectFourGame connectFourGame; // The game logic for Connect Four
  private ConnectFourBoard connectFourBoard;
  private Player currentPlayer;
  private com.omg.games.connectfour.GameStatus gameStatus;

  public ConnectFourFramework(GameClient gameClient, ConnectFourGame connectFourGame, ConnectFourBoard connectFourBoard) {
    super(gameClient);
    this.connectFourGame = connectFourGame;
    this.connectFourBoard = connectFourBoard;
  }

  @Override
  public void initializeGame() {
    // Add Chat Component
    ChatComponent chatComponent = new ChatComponent(this);
    addGameComponent(chatComponent);

    // Add Leaderboard Component
    LeaderboardComponent leaderboardComponent = new LeaderboardComponent(this);
    addGameComponent(leaderboardComponent);

    // Initialize the game and start
    startGame();
  }

  @MessageHandler("CONNECT_FOUR_START")
  public void startGame() {
    try {
      com.omg.games.connectfour.GameStatus status = connectFourGame.startGame(); // Start the game in ConnectFourGame
      this.gameStatus = status;

      // Update the GUI that the game has started
      Platform.runLater(() -> {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Game Started");
        alert.setHeaderText("The game has started!");
        alert.setContentText("Player " + currentPlayer.getColour() + " goes first.");
        alert.showAndWait();
      });

    } catch (InterruptedException e) {
      e.printStackTrace();
    }
  }

  @MessageHandler("CONNECT_FOUR_MOVE")
  public void playerMove(int column) {
    boolean moveSuccess = connectFourGame.playerMove(column);

    if (moveSuccess) {
      updateGameStatus();
    } else {
      Platform.runLater(() -> {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Invalid Move");
        alert.setHeaderText("Invalid Move");
        alert.setContentText("The selected column is full. Please try another column.");
        alert.showAndWait();
      });
    }
  }

  @MessageHandler("CONNECT_FOUR_FORFEIT")
  public void playerForfeit() {
    connectFourGame.playerForfeit(currentPlayer);

    Platform.runLater(() -> {
      Alert alert = new Alert(AlertType.INFORMATION);
      alert.setTitle("Forfeit");
      alert.setHeaderText("A player has forfeited");
      alert.setContentText("The other player wins the game.");
      alert.showAndWait();
    });
  }

  private void updateGameStatus() {
    if (connectFourGame.getGameStatus() == com.omg.games.connectfour.GameStatus.RED_WON) {
      Platform.runLater(() -> {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Game Over");
        alert.setHeaderText("Red Wins!");
        alert.setContentText("Congratulations, Red player!");
        alert.showAndWait();
      });
    } else if (connectFourGame.getGameStatus() == com.omg.games.connectfour.GameStatus.BLACK_WON) {
      Platform.runLater(() -> {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Game Over");
        alert.setHeaderText("Black Wins!");
        alert.setContentText("Congratulations, Black player!");
        alert.showAndWait();
      });
    } else if (connectFourGame.getGameStatus() == com.omg.games.connectfour.GameStatus.DRAW) {
      Platform.runLater(() -> {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Game Over");
        alert.setHeaderText("It's a Draw!");
        alert.setContentText("The game ended in a draw.");
        alert.showAndWait();
      });
    } else {
      Platform.runLater(() -> {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Game In Progress");
        alert.setHeaderText("The game is still ongoing.");
        alert.setContentText("It's the next player's turn.");
        alert.showAndWait();
      });
    }
  }
}
