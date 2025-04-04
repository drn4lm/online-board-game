package com.omg.matchmaking;

public enum GameType
{
    CHESS, CONNECT4, TICTACTOE;

    public static GameType getType(String type) {
      switch (type)
      {
        case "Chess" ->
        {
          return CHESS;
        }
        case "Connect4" ->
        {
          return CONNECT4;
        }
        case "TicTacToe" ->
        {
          return TICTACTOE;
        }
      }
      return null;
    }
}
