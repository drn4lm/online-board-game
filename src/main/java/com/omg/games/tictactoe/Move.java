package main.java.com.omg.games.tictactoe;

public class Move {
  private int row;
  private int col;
  private Marker marker;

  public Move(int row, int col, Marker marker) {
    this.row = row;
    this.col = col;
    this.marker = marker;
  }

  public int getRow() {
    return this.row;
  }

  public void setRow(int row) {
    this.row = row;
  }

  public int getCol() {
    return this.col;
  }

  public void setCol(int col) {
    this.col = col;
  }

  public Marker getMarker() {
    return this.marker;
  }

  public void setMarker(Marker marker) {
    this.marker = marker;
  }
}
