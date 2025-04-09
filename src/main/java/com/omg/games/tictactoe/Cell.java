package com.omg.games.tictactoe;

public class Cell {
  private Marker marker;  // The marker to be placed in the cell

  /**
   * Constructor for the cell class
   */
  public Cell() {
    this.marker = Marker.EMPTY;
  }

  /**
   * Setter for the marker field
   * @param marker - the symbol to set in the cell
   */
  public void setMarker(Marker marker) {
    this.marker = marker;
  }

  /**
   * Getter for the marker field
   * @return - the symbol that is in the cell
   */
  public Marker getMarker() {
    return this.marker;
  }

  /**
   * Checks if the cell is empty
   * @return - true if the cell is empty, false otherwise
   */
  public boolean isEmpty() {
    return this.marker == Marker.EMPTY;
  }
}
