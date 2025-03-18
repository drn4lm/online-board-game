package main.java.com.omg.games.tictactoe;

import java.util.ArrayList;
import java.util.List;

public class Board {
  private Cell[][] cells = new Cell[2][2];
  private List<Move> moves = new ArrayList<Move>();

  public Board() {

  }
  public Cell getCell(int row, int col)
  {
    return this.cells[row][col];
  }

  public void setCell(int row, int col, Marker marker) {
    this.cells[row][col].setMarker(marker);
  }

  public void display() {

  }

  public boolean markCell(Move move) {
    if (this.cells[move.getRow()][move.getCol()].isEmpty()) {
      this.setCell(move.getRow(), move.getCol(), move.getMarker());
      return true;
    } else
      return false;
  }

  public boolean checkWin(Marker marker) {
    return false;
  }

  public boolean isFull() {
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        if (this.cells[i][j].isEmpty())
          return false;
      }
    }
    return true;
  }
}
