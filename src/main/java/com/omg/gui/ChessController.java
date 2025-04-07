package com.omg.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.text.Text;
import javafx.scene.layout.GridPane;
import javafx.event.ActionEvent;

public class ChessController {

  private char currentPlayer = 'W';
  private boolean isGameOver = false;
  private Button selectedButton = null;
  private int selectedRow = -1;
  private int selectedCol = -1;

  private static final String WHITE_PAWN = "♙";
  private static final String WHITE_ROOK = "♖";
  private static final String WHITE_KNIGHT = "♘";
  private static final String WHITE_BISHOP = "♗";
  private static final String WHITE_QUEEN = "♕";
  private static final String WHITE_KING = "♔";
  private static final String BLACK_PAWN = "♟";
  private static final String BLACK_ROOK = "♜";
  private static final String BLACK_KNIGHT = "♞";
  private static final String BLACK_BISHOP = "♝";
  private static final String BLACK_QUEEN = "♛";
  private static final String BLACK_KING = "♚";

  private String[][] chessBoardState = new String[8][8];

  @FXML
  private Text currentTurnText;
  @FXML
  private GridPane chessBoardGrid;
  @FXML
  private Button[][] chessBoardButtons = new Button[8][8];

  @FXML
  public void initialize() {
    for (int row = 0; row < 8; row++) {
      for (int col = 0; col < 8; col++) {
        String buttonId = String.format("cell%d%d", row, col);
        Button button = (Button) chessBoardGrid.lookup("#" + buttonId);
        if (button != null) {
          chessBoardButtons[row][col] = button;
          button.setOnAction(this::handleButtonClick);
          if ((row + col) % 2 == 0) {
            button.setStyle("-fx-background-color: white; -fx-text-fill: black; -fx-font-size: 24px;");
          } else {
            button.setStyle("-fx-background-color: gray; -fx-text-fill: black; -fx-font-size: 24px;");
          }
        }
      }
    }
    setupChessBoard();
    updateTurnStatus();
  }

  private void setupChessBoard() {
    for (int row = 0; row < 8; row++) {
      for (int col = 0; col < 8; col++) {
        chessBoardState[row][col] = "";
      }
    }

    chessBoardState[0][0] = BLACK_ROOK;
    chessBoardState[0][1] = BLACK_KNIGHT;
    chessBoardState[0][2] = BLACK_BISHOP;
    chessBoardState[0][3] = BLACK_QUEEN;
    chessBoardState[0][4] = BLACK_KING;
    chessBoardState[0][5] = BLACK_BISHOP;
    chessBoardState[0][6] = BLACK_KNIGHT;
    chessBoardState[0][7] = BLACK_ROOK;
    for (int col = 0; col < 8; col++) {
      chessBoardState[1][col] = BLACK_PAWN;
    }

    chessBoardState[7][0] = WHITE_ROOK;
    chessBoardState[7][1] = WHITE_KNIGHT;
    chessBoardState[7][2] = WHITE_BISHOP;
    chessBoardState[7][3] = WHITE_QUEEN;
    chessBoardState[7][4] = WHITE_KING;
    chessBoardState[7][5] = WHITE_BISHOP;
    chessBoardState[7][6] = WHITE_KNIGHT;
    chessBoardState[7][7] = WHITE_ROOK;
    for (int col = 0; col < 8; col++) {
      chessBoardState[6][col] = WHITE_PAWN;
    }

    refreshBoardDisplay();
  }

  private void refreshBoardDisplay() {
    for (int row = 0; row < 8; row++) {
      for (int col = 0; col < 8; col++) {
        Button button = chessBoardButtons[row][col];
        if (button != null) {
          button.setText(chessBoardState[row][col]);
        }
      }
    }
  }

  private void updateTurnStatus() {
    currentTurnText.setText("Player " + (currentPlayer == 'W' ? "White" : "Black") + "'s Turn");
  }

  @FXML
  private void handleButtonClick(ActionEvent event) {
    if (isGameOver) {
      System.out.println("Game Over! No more moves can be made.");
      return;
    }

    Button clickedButton = (Button) event.getSource();
    int row = GridPane.getRowIndex(clickedButton);
    int col = GridPane.getColumnIndex(clickedButton);

    if (selectedButton == null) {
      String piece = chessBoardState[row][col];
      if (!piece.isEmpty() && ((currentPlayer == 'W' && isWhitePiece(piece)) || (currentPlayer == 'B' && !isWhitePiece(piece)))) {
        selectedButton = clickedButton;
        selectedRow = row;
        selectedCol = col;
        clickedButton.setStyle(clickedButton.getStyle() + "; -fx-border-color: yellow; -fx-border-width: 2;");
      }
    } else {
      if (isValidMove(selectedRow, selectedCol, row, col)) {
        chessBoardState[row][col] = chessBoardState[selectedRow][selectedCol];
        chessBoardState[selectedRow][selectedCol] = "";
        refreshBoardDisplay();
        selectedButton.setStyle(selectedButton.getStyle().replace("; -fx-border-color: yellow; -fx-border-width: 2;", ""));
        selectedButton = null;
        currentPlayer = (currentPlayer == 'W') ? 'B' : 'W';
        updateTurnStatus();
      } else {
        selectedButton.setStyle(selectedButton.getStyle().replace("; -fx-border-color: yellow; -fx-border-width: 2;", ""));
        selectedButton = null;
      }
    }
  }

  private boolean isWhitePiece(String piece) {
    return piece.equals(WHITE_PAWN) || piece.equals(WHITE_ROOK) || piece.equals(WHITE_KNIGHT) || piece.equals(WHITE_BISHOP) || piece.equals(WHITE_QUEEN) || piece.equals(WHITE_KING);
  }

  private boolean isValidMove(int fromRow, int fromCol, int toRow, int toCol) {
    String fromPiece = chessBoardState[fromRow][fromCol];
    String toPiece = chessBoardState[toRow][toCol];

    if (!toPiece.isEmpty()) {
      boolean fromIsWhite = isWhitePiece(fromPiece);
      boolean toIsWhite = isWhitePiece(toPiece);
      if (fromIsWhite == toIsWhite) {
        return false;
      }
    }

    return true;
  }

  public void gameOver(String winner) {
    isGameOver = true;
    currentTurnText.setText(winner + " Wins!");
  }
}
