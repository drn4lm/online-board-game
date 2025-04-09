package com.omg.games.tictactoe;

import java.util.ArrayList;
import java.util.List;

import com.omg.log.Log;

public class Board {

  private Cell[][]   cells = new Cell[3][3];  // Array of cells representing the game board

  /**
   * Constructor for the game board
   */
  protected Board() {
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        cells[i][j] = new Cell();
      }
    }
  }

  /**
   * Getter for the game board
   * @return - the 2d array of cells representing the game board
   */
  protected Cell[][] getBoard()
  {
    return cells;
  }

  /**
   * Setter for the game board
   * @param cells - the 2d array of cells representing the game board
   */
  protected void setboard(Cell[][] cells)
  {
    this.cells = cells;
  }


  /**
   * Getter for the specified cell in the board
   * @param row - the row of the cell to get
   * @param col - the column of the cell to get
   * @return -  the cell in the row and column specified
   */
  protected Cell getCell(int row, int col) {
    return this.cells[row][col];
  }

  /**
   * Setter for the specified cell in the board
   * @param row - the row of the cell to set
   * @param col - the row of the cell to set
   * @param marker - the symbol to place in the cell
   */
  protected void setCell(int row, int col, Marker marker) {
    this.cells[row][col].setMarker(marker);
  }

  public void display() {
    Log.info("Board:");
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        Marker m = cells[i][j].getMarker();
        System.out.print(m == Marker.EMPTY ? "-" : m);
        if (j < 2) System.out.print(" | ");
      }
      Log.info("");
      if (i < 2) Log.info("---------");
    }
  }

  /**
   * Marks cells
   * @param move - the move that the player wishes to make
   * @return - Returns true if the symbol could be placed in the cell, false otherwise
   */
  protected boolean markCell(Move move) {
    // Check if cell is empty
    if (this.cells[move.getRow()][move.getCol()].isEmpty()) {
      // Set cell marker to marker of player whose move it is
      this.setCell(move.getRow(), move.getCol(), move.getMarker());
      return true;
    } else {
      // Cell is occupied already
      return false;
    }
  }

  /**
   * Checks if the game board is in a winning configuration
   * @param marker - the symbol that is being checked for 3 in a row
   * @return - true if there is a win, false otherwise
   */
  protected boolean checkWin(Marker marker) {
    for (int i = 0; i < 3; i++) {
      // Check if column has win
      if (cells[i][0].getMarker() == marker && cells[i][1].getMarker() == marker && cells[i][2].getMarker() == marker)
        return true;
      // Check if row has win
      if (cells[0][i].getMarker() == marker && cells[1][i].getMarker() == marker && cells[2][i].getMarker() == marker)
        return true;
    }
    // Check if \ diagonal has win
    if (cells[0][0].getMarker() == marker && cells[1][1].getMarker() == marker && cells[2][2].getMarker() == marker)
      return true;
    // Check if / diagonal has win
    if (cells[0][2].getMarker() == marker && cells[1][1].getMarker() == marker && cells[2][0].getMarker() == marker)
      return true;

    return false;
  }

  /**
   * Check if the game board is full
   * @return - true if the game board is full, false otherwise
   */
  protected boolean isFull() {
    for (int i = 0; i < 3; i++)
      for (int j = 0; j < 3; j++)
        if (this.cells[i][j].isEmpty())
          return false;
    return true;
  }
}
