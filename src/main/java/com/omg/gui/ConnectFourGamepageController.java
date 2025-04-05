package com.omg.gui;

import javafx.fxml.FXML;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class ConnectFourGamepageController {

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
  void openConnectFourGame(MouseEvent event) {
    // Please write in the code for opening up a pop-up of the game instance
  }

  public void setBorderPane(BorderPane pane) {
    this.mainPane = pane;
  }
}
