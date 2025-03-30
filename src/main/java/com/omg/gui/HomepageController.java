package com.omg.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
public class HomepageController {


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
  void switchToChessGamepage(MouseEvent event) {
    System.out.println("chess");
  }

  @FXML
  void switchToConnectFourGamepage(MouseEvent event) {
    System.out.println("four");
  }

  @FXML
  void switchToTictactoeGamepage(MouseEvent event) {
    System.out.println("tictactoe");
  }

}
