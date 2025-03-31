package com.omg.gui;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class ChessGamepageController {

  @FXML
  private VBox currentPage;

  @FXML
  private BorderPane mainPane;

  public void setBorderPane(BorderPane pane) {
    this.mainPane = pane;
  }
}
