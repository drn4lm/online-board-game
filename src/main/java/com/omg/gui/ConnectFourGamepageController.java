package com.omg.gui;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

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
  private void openConnectFourGame(MouseEvent event) {
    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("ConnectFour.fxml"));
      Parent root = loader.load();

      Scene scene = new Scene(root);
      scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());

      Stage stage = new Stage();
      stage.setTitle("Connect Four");
      stage.setScene(scene);
      stage.show();

    } catch (IOException e) {
      e.printStackTrace();
      Alert alert = new Alert(Alert.AlertType.ERROR);
      alert.setTitle("Error");
      alert.setHeaderText("Unable to load Connect Four");
      alert.setContentText(e.getMessage());
      alert.showAndWait();
    }
  }

  public void setBorderPane(BorderPane pane) {
    this.mainPane = pane;
  }
}
