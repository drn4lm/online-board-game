package com.omg.gui;

import com.omg.games.ConnectFourFramework;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;

public class ConnectFourGamepageController {

  @FXML
  private BorderPane mainPane;

  @FXML
  private Button startGameButton;
  @FXML
  private Button forfeitButton;

  private ConnectFourFramework connectFourFramework;

  @FXML
  public void initialize() {
    // Initialize buttons
    startGameButton.setOnAction(e -> startGame());
    forfeitButton.setOnAction(e -> forfeitGame());
  }

  // Start the game
  private void startGame() {
    if (connectFourFramework != null) {
      // Call server to start the game
      connectFourFramework.startGame();
    } else {
      System.out.println("ConnectFourFramework is not initialized.");
    }
  }

  // Forfeit the game
  private void forfeitGame() {
    if (connectFourFramework != null) {
      // Call server to handle forfeit
      connectFourFramework.playerForfeit();
      // Show forfeit message
      Alert alert = new Alert(Alert.AlertType.INFORMATION);
      alert.setTitle("Game Over");
      alert.setHeaderText("A player has forfeited.");
      alert.setContentText("The other player wins.");
      alert.showAndWait();
    } else {
      System.out.println("ConnectFourFramework is not initialized.");
    }
  }

  // Set the ConnectFourFramework instance from the main page
  public void setConnectFourFramework(ConnectFourFramework connectFourFramework) {
    this.connectFourFramework = connectFourFramework;
  }

  // Method to launch the Connect Four game window (already provided by your logic)
  @FXML
  private void openConnectFourGame(MouseEvent event) {
    // Existing logic to open Connect Four window
  }

  // Set the BorderPane of the page (for navigation)
  public void setBorderPane(BorderPane pane) {
    this.mainPane = pane;
  }
}
