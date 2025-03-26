package com.omg.games.tictactoe;

import java.util.ArrayList;
import java.util.List;

public class Board {
  private Cell[][] cells = new Cell[3][3];
  private List<Move> moves = new ArrayList<>();

  public Board() {
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        cells[i][j] = new Cell();
      }
    }
  }

  public Cell getCell(int row, int col) {
    return this.cells[row][col];
  }

  public void setCell(int row, int col, Marker marker) {
    this.cells[row][col].setMarker(marker);
  }

  public void display() {
    System.out.println("Board:");
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        Marker m = cells[i][j].getMarker();
        System.out.print(m == Marker.EMPTY ? "-" : m);
        if (j < 2) System.out.print(" | ");
      }
      System.out.println();
      if (i < 2) System.out.println("---------");
    }
  }

  public boolean markCell(Move move) {
    if (this.cells[move.getRow()][move.getCol()].isEmpty()) {
      this.setCell(move.getRow(), move.getCol(), move.getMarker());
      return true;
    } else {
      return false;
    }
  }

  public boolean checkWin(Marker marker) {
    for (int i = 0; i < 3; i++) {
      if (cells[i][0].getMarker() == marker && cells[i][1].getMarker() == marker && cells[i][2].getMarker() == marker)
        return true;
      if (cells[0][i].getMarker() == marker && cells[1][i].getMarker() == marker && cells[2][i].getMarker() == marker)
        return true;
    }
    if (cells[0][0].getMarker() == marker && cells[1][1].getMarker() == marker && cells[2][2].getMarker() == marker)
      return true;
    if (cells[0][2].getMarker() == marker && cells[1][1].getMarker() == marker && cells[2][0].getMarker() == marker)
      return true;

    return false;
  }

  public boolean isFull() {
    for (int i = 0; i < 3; i++)
      for (int j = 0; j < 3; j++)
        if (this.cells[i][j].isEmpty())
          return false;
    return true;
  }
}
