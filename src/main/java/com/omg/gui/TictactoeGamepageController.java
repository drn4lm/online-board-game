package com.omg.gui;

import com.omg.games.TicTacToeFramework;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;

public class TictactoeGamepageController {

  @FXML
  private BorderPane mainPane;
  @FXML
  private Button startGameButton;
  @FXML
  private Button forfeitButton;

  private TicTacToeFramework ticTacToeFramework;

  @FXML
  public void initialize() {
    // Wire buttons
    startGameButton.setOnAction(e -> startGame());
    forfeitButton.setOnAction(e -> forfeitGame());
  }

  // Start the game
  private void startGame() {
    if (ticTacToeFramework != null) {
      // Notify server to start the game
      ticTacToeFramework.start();
    } else {
      System.out.println("TicTacToeFramework is not initialized.");
    }
  }

  // Forfeit the game
  private void forfeitGame() {
    if (ticTacToeFramework != null) {
      // Handle forfeit
      ticTacToeFramework.forfeit();
      Alert alert = new Alert(Alert.AlertType.INFORMATION);
      alert.setTitle("Game Over");
      alert.setHeaderText("A player has forfeited.");
      alert.setContentText("The other player wins.");
      alert.showAndWait();
    } else {
      System.out.println("TicTacToeFramework is not initialized.");
    }
  }

  // Set the TicTacToeFramework instance from the main page
  public void setTicTacToeFramework(TicTacToeFramework ticTacToeFramework) {
    this.ticTacToeFramework = ticTacToeFramework;
  }

  // Set the BorderPane of the page (for navigation)
  public void setBorderPane(BorderPane pane) {
    this.mainPane = pane;
  }
}
