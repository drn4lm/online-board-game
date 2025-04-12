package com.omg.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.io.IOException;

public class TictactoeGamepageController
{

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
  public void initialize()
  {

  }

  @FXML
  private void openRoomSelection(ActionEvent event)
  {
    try
    {
      // Load the new VBox from the FXML file.
      FXMLLoader loader  = new FXMLLoader(TicTacToeRoomSelectionController.class.getResource("TicTacToeRoomSelectionPage.fxml"));
      VBox       newPage = loader.load();

      TicTacToeRoomSelectionController ticTacToeRoomSelectionController = loader.getController();
      ticTacToeRoomSelectionController.setInitialWidth(initialWidth);
      ticTacToeRoomSelectionController.setInitialHeight(initialHeight);
      ticTacToeRoomSelectionController.setBorderPane(mainPane);

      mainPane.setCenter(newPage);

      currentPage = newPage;

    } catch (IOException e)
    {
      e.printStackTrace();
      Alert alert = new Alert(Alert.AlertType.ERROR);
      alert.setTitle("Error");
      alert.setHeaderText("Unable to load Tic Tac Toe");
      alert.setContentText(e.getMessage());
      alert.showAndWait();
    }
  }

  @FXML
  private void openLeaderboard(ActionEvent event)
  {
    try
    {
      // Load the new VBox from the FXML file.
      FXMLLoader loader  = new FXMLLoader(TicTacToeLeaderboardController.class.getResource("TicTacToeLeaderboard.fxml"));
      VBox       newPage = loader.load();

      TicTacToeLeaderboardController tictactoeLeaderboardController = loader.getController();
      tictactoeLeaderboardController.setBorderPane(mainPane);

      mainPane.setCenter(newPage);

      currentPage = newPage;

    } catch (IOException e)
    {
      e.printStackTrace();
    }
  }

  public void setInitialWidth(double initialWidth)
  {
    this.initialWidth = initialWidth;
  }

  public void setInitialHeight(double initialHeight)
  {
    this.initialHeight = initialHeight;
  }

  public void setBorderPane(BorderPane pane)
  {
    this.mainPane = pane;

    // Listen to size changes
    mainPane.widthProperty().addListener((obs, oldWidth, newWidth) -> updateBlur());
    mainPane.heightProperty().addListener((obs, oldHeight, newHeight) -> updateBlur());

    // Set initial effect
    pageImage.setEffect(blurEffect);

    updateBlur();
  }

  private void updateBlur()
  {
    if (initialWidth <= 0 || initialHeight <= 0)
      return;

    double currentWidth  = mainPane.getWidth();
    double currentHeight = mainPane.getHeight();

    if (currentWidth > initialWidth || currentHeight > initialHeight)
    {
      double blur = ((currentWidth - initialWidth) + (currentHeight - initialHeight)) / 10;

      double blurRadius = Math.min((blur - 1), 5000);
      blurEffect.setRadius(blurRadius);
    } else
    {
      blurEffect.setRadius(0);
    }
  }
}
