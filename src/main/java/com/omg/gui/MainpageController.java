package com.omg.gui;

import com.omg.games.ConnectFourFramework;
import com.omg.network.GameClient;
import com.omg.games.connectfour.ConnectFourGame;
import com.omg.games.connectfour.ConnectFourBoard;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.io.IOException;

public class MainpageController {

  @FXML
  private Button connectFourGamepageButton;

  @FXML
  private VBox currentPage;

  @FXML
  private BorderPane mainPane;

  private ConnectFourFramework connectFourFramework;

  @FXML
  void initialize() {
    // Initialize the Connect Four Framework when the button is clicked
    connectFourGamepageButton.setOnAction(e -> openConnectFourGamepage());
  }

  // Method to open the Connect Four game page
  private void openConnectFourGamepage() {
    try {
      // Initialize game components
      ConnectFourBoard connectFourBoard = new ConnectFourBoard();
      ConnectFourGame connectFourGame = new ConnectFourGame(1, "Player1", 2, "Player2", 60); // Example player IDs and time

      // Initialize GameClient with necessary arguments
      GameClient gameClient = new GameClient("localhost", 8080); // Pass the host and port parameters here

      // Initialize ConnectFourFramework and pass game client and board
      connectFourFramework = new ConnectFourFramework(gameClient, connectFourGame, connectFourBoard);

      // Load the Connect Four game page
      FXMLLoader loader = new FXMLLoader(getClass().getResource("ConnectFourGamepage.fxml"));
      VBox newPage = loader.load();

      // Get the controller and set necessary references
      ConnectFourGamepageController controller = loader.getController();
      controller.setBorderPane(mainPane);
      controller.setConnectFourFramework(connectFourFramework); // Pass the framework to the controller

      // Set the new page in the mainPane
      mainPane.setCenter(newPage);
      currentPage = newPage;

      // Initialize the game, the game starts here
      connectFourFramework.initializeGame(); // Starts the game process

    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  // Set the BorderPane for the main page
  public void setBorderPane(BorderPane mainPane) {
    this.mainPane = mainPane;  // Set the passed BorderPane to the instance variable
  }
}
