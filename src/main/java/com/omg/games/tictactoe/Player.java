package main.java.com.omg.games.tictactoe;

public abstract class Player {
  private String name;
  private Marker marker;

  public String getName() {
    return this.name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public Marker getMarker() {
    return this.marker;
  }

  public void setMarker(Marker marker) {
    this.marker = marker;
  }

  public abstract Move makeMove();
}
