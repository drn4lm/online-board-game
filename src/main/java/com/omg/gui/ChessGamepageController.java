package com.omg.gui;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ChessGamepageController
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
  void openChessGame(MouseEvent event)
  {
    try
    {
      // Load Chess game logic (Chess.fxml)
      FXMLLoader loader    = new FXMLLoader(getClass().getResource("Chess.fxml"));
      Parent     chessGame = loader.load();

      // Set up the ChessController (the actual game logic)
      ChessController chessController = loader.getController();

      // Open a new window or show the chess game on the current pane
      Stage gameStage = new Stage();
      gameStage.setTitle("Chess Game");
      gameStage.setScene(new Scene(chessGame));
      gameStage.show();

    } catch (IOException e)
    {
      e.printStackTrace();
    }
  }

  public void setBorderPane(BorderPane pane)
  {
    this.mainPane = pane;
  }
}
