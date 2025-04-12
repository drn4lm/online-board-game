package com.omg.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class TictactoeGamepageController {

  @FXML
  private VBox currentPage;

  @FXML
  private BorderPane mainPane;

  @FXML
  private AnchorPane gameHistoryScrollPane;

  @FXML
  private ScrollPane openLobbiesScrollPane;

  @FXML
  private AnchorPane rankingsScrollPane;

  @FXML
  private AnchorPane rankingsScrollPane1;

  @FXML
  private ImageView pageImage;

  private double initialWidth = -1;

  private double initialHeight = -1;

  private GaussianBlur blurEffect = new GaussianBlur(0);

  @FXML
  private void openTictactoeGame(ActionEvent event) {
    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("TicTacToe.fxml"));
      Parent root = loader.load();
      Scene scene = new Scene(root);
      Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
      stage.setScene(scene);
      stage.show();
    } catch (IOException e) {
      e.printStackTrace();
      Alert alert = new Alert(Alert.AlertType.ERROR);
      alert.setTitle("Error");
      alert.setHeaderText("Unable to load Tic Tac Toe");
      alert.setContentText(e.getMessage());
      alert.showAndWait();
    }
  }

  @FXML
  private void openLeaderboard(ActionEvent event) {
    try {
      // Load the new VBox from the FXML file.
      FXMLLoader loader  = new FXMLLoader(getClass().getResource("TicTacToeLeaderboard.fxml"));
      VBox newPage = loader.load();

      TicTacToeLeaderboardController tictactoeLeaderboardController = loader.getController();
      tictactoeLeaderboardController.setBorderPane(mainPane);

      mainPane.setCenter(newPage);

      currentPage = newPage;

    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  public void setBorderPane(BorderPane pane) {
    this.mainPane = pane;

    // Listen to size changes
    mainPane.widthProperty().addListener((obs, oldWidth, newWidth) -> updateBlur());
    mainPane.heightProperty().addListener((obs, oldHeight, newHeight) -> updateBlur());

    // Set initial effect
    pageImage.setEffect(blurEffect);

    updateBlur();
  }

  private void updateBlur() {
    if (initialWidth <= 0 || initialHeight <= 0) return;

    double currentWidth = mainPane.getWidth();
    double currentHeight = mainPane.getHeight();

    if (currentWidth > initialWidth || currentHeight > initialHeight) {
      double blur = ((currentWidth - initialWidth) + (currentHeight - initialHeight)) / 10;

      double blurRadius = Math.min((blur - 1), 5000);
      blurEffect.setRadius(blurRadius);
    } else {
      blurEffect.setRadius(0);
    }
  }

  public void setInitialHeight(int i)
  {
    initialHeight = i;
  }

  public void setInitialWidth(int i)
  {
    initialWidth = i;
  }
}
