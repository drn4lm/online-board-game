package main.java.com.omg.games.tictactoe;

import java.util.List;

public class Game {
  private Board board;
  private List<Player> players;
  private Player currentPlayer;
  private GameState state;

  public Game(Board board, List<Player> players, Player currentPlayer, GameState state) {
    this.board = board;
    this.players = players;
    this.currentPlayer = currentPlayer;
    this.state = state;
  }

  public Board getBoard() {
    return this.board;
  }

  public void setBoard(Board board) {
    this.board = board;
  }

  public List<Player> getPlayers() {
    return this.players;
  }

  public void setPlayers(List<Player> players) {
    this.players = players;
  }

  public Player getCurrentPlayer() {
    return this.currentPlayer;
  }

  public void setCurrentPlayer(Player currentPlayer) {
    this.currentPlayer = currentPlayer;
  }

  public GameState getState() {
    return state;
  }

  public void setState(GameState state) {
    this.state = state;
  }

  public void start() {

  }

  public void playTurn() {

  }

  public void switchPlayer() {

  }

  public boolean checkGameOver() {
    return false;
  }
}
