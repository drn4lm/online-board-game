package com.omg.games;

import com.omg.gameframework.GameFramework;
import com.omg.games.components.ChatComponent;
import com.omg.games.components.LeaderboardComponent;
import com.omg.games.components.TicTacToeMovementComponent;
import com.omg.games.tictactoe.*;
import com.omg.log.Log;
import com.omg.network.GameClient;

import java.util.List;

public class TicTacToeFramework extends GameFramework
{
  private Board        m_Board;
  private List<Player> m_Players;
  private Player       m_CurrentPlayer;
  private GameState    m_State;

  public TicTacToeFramework(GameClient gameClient, List<Player> players, Board board)
  {
    super(gameClient);

    m_Board         = board;
    m_Players       = players;
    m_CurrentPlayer = players.get(0);
    m_State         = GameState.IN_PROGRESS;
  }

  @Override
  public void initializeGame()
  {
    // Add Chat Component.
    ChatComponent chatComponent = new ChatComponent(this);
    addGameComponent(chatComponent);

    // Add Leaderboard Component.
    LeaderboardComponent leaderboardComponent = new LeaderboardComponent(this);
    addGameComponent(leaderboardComponent);

    // Add TicTacToe Move Component.
    TicTacToeMovementComponent ticTacToeMovementComponent = new TicTacToeMovementComponent(this, m_Board);
    addGameComponent(ticTacToeMovementComponent);
  }

  private void switchPlayer()
  {
    m_CurrentPlayer = (m_CurrentPlayer == m_Players.get(0)) ? m_Players.get(1) : m_Players.get(0);
  }

  public void start()
  {
    while (m_State == GameState.IN_PROGRESS)
    {
      m_Board.display();
      Log.info(m_CurrentPlayer.getName() + "'s turn (" + m_CurrentPlayer.getMarker() + ")");
      boolean moveMade = false;
      while (!moveMade)
      {
        Move move = m_CurrentPlayer.makeMove();
        moveMade = m_Board.markCell(move);
        if (!moveMade)
        {
          Log.error("Cell already taken. Try again.");
        }
      }

      if (m_Board.checkWin(m_CurrentPlayer.getMarker()))
      {
        m_Board.display();
        m_State = m_CurrentPlayer.getMarker() == Marker.X ? GameState.X_WINS : GameState.O_WINS;
        Log.info("Player " + m_CurrentPlayer.getName() + " wins!");
      } else if (m_Board.isFull())
      {
        m_Board.display();
        m_State = GameState.DRAW;
        Log.info("Game is a draw!");
      } else
      {
        switchPlayer();
      }
    }
  }

  public Player getCurrentPlayer()
  {
    return m_CurrentPlayer;
  }

  public GameState getGameState()
  {
    return m_State;
  }

  public Board getBoard()
  {
    return m_Board;
  }
}
