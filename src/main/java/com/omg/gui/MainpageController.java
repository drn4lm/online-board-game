package com.omg.gui;

import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.scene.effect.GaussianBlur;


import java.io.IOException;

public class MainpageController {

  @FXML
  private Button chessGamepageButton;

  @FXML
  private Button connectFourGamepageButton;

  @FXML
  private VBox gameCardChess;

  @FXML
  private VBox gameCardConnectFour;

  @FXML
  private VBox gameCardTictactoe;

  @FXML
  private Button tictactoeGamepageButton;

  @FXML
  private BorderPane mainPane;

  @FXML
  private VBox currentPage;

  @FXML
  private ImageView pageImage;


  private double initialWidth = -1;
  private double initialHeight = -1;

  private GaussianBlur blurEffect = new GaussianBlur(0);
  @FXML
  public void initialize() {

  }

  @FXML
  void switchToChessGamepage(MouseEvent event) {
    try {
      // Load the new VBox from the FXML file.
      FXMLLoader loader  = new FXMLLoader(getClass().getResource("ChessGamepage.fxml"));
      VBox newPage = loader.load();

      ChessGamepageController chessGamepageController = loader.getController();
      chessGamepageController.setBorderPane(mainPane);

      mainPane.setCenter(newPage);

      currentPage = newPage;

    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  @FXML
  void switchToTictactoeGamepage(MouseEvent event) {
    try {
      // Load the new VBox from the FXML file.
      FXMLLoader loader  = new FXMLLoader(getClass().getResource("TictactoeGamepage.fxml"));
      VBox newPage = loader.load();

      TictactoeGamepageController tictactoeGamepageController = loader.getController();
      tictactoeGamepageController.setBorderPane(mainPane);

      mainPane.setCenter(newPage);

      currentPage = newPage;

    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  @FXML
  void switchToConnectFourGamepage(MouseEvent event) {
    try {
      // Load the new VBox from the FXML file.
      FXMLLoader loader  = new FXMLLoader(getClass().getResource("ConnectFourGamepage.fxml"));
      VBox newPage = loader.load();

      ConnectFourGamepageController connectFourGamepageController = loader.getController();
      connectFourGamepageController.setBorderPane(mainPane);

      mainPane.setCenter(newPage);

      currentPage = newPage;

    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  public void setInitialWidth(double initialWidth) {
    this.initialWidth = initialWidth;
  }

  public double getInitialWidth()
  {
    return initialWidth;
  }

  public void setInitialHeight(double initialHeight) {
    this.initialHeight = initialHeight;
  }

  public double getInitialHeight()
  {
    return initialHeight;
  }

  public void setBorderPane(BorderPane pane) {
    this.mainPane = pane;


    mainPane.layoutBoundsProperty().addListener((obs, oldBounds, newBounds) -> {
      if (initialWidth == -1 && initialHeight == -1) {
        initialWidth = newBounds.getWidth();
        initialHeight = newBounds.getHeight();
      }
    });

    // Listen to size changes
    mainPane.widthProperty().addListener((obs, oldWidth, newWidth) -> updateBlur());
    mainPane.heightProperty().addListener((obs, oldHeight, newHeight) -> updateBlur());

    // Set initial effect
    pageImage.setEffect(blurEffect);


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
}
