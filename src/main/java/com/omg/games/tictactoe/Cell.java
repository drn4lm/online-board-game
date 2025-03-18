package main.java.com.omg.games.tictactoe;

public class Cell {
  private Marker marker;

  public Cell() {
    this.marker = Marker.EMPTY;
  }

  public void setMarker(Marker marker) {
    this.marker = marker;
  }

  public boolean isEmpty() {
    return this.marker == Marker.EMPTY;
  }
}
