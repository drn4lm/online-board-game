package com.omg.games;

import com.omg.gameframework.GameFramework;
import com.omg.games.components.ChatComponent;
import com.omg.games.components.LeaderboardComponent;
import com.omg.games.components.TicTacToeMovementComponent;
import com.omg.games.tictactoe.Board;
import com.omg.games.tictactoe.GameState;
import com.omg.games.tictactoe.Marker;
import com.omg.games.tictactoe.Move;
import com.omg.games.tictactoe.Player;
import com.omg.network.GameClient;
import com.omg.log.Log;
import com.omg.network.TransmitMode;

import java.util.List;
import java.util.Optional;

public class TicTacToeFramework extends GameFramework {
  private Board        m_Board;
  private List<Player> m_Players;
  private Player    m_CurrentPlayer;
  private GameState m_State;

  public TicTacToeFramework(GameClient gameClient, List<Player> players, Board board) {
    super(gameClient);
    m_Board = board;
    m_Players = players;
    m_CurrentPlayer = players.get(0);
    m_State = GameState.IN_PROGRESS;
  }

  @Override
  public void initializeGame() {
    // Add components
    ChatComponent chatComponent = new ChatComponent(this);
    addGameComponent(chatComponent);

    LeaderboardComponent leaderboardComponent = new LeaderboardComponent(this);
    addGameComponent(leaderboardComponent);

    TicTacToeMovementComponent ticTacToeMovementComponent = new TicTacToeMovementComponent(this, m_Board);
    addGameComponent(ticTacToeMovementComponent);
  }

  private void switchPlayer() {
    m_CurrentPlayer = (m_CurrentPlayer == m_Players.get(0)) ? m_Players.get(1) : m_Players.get(0);
  }

  public void start() {
    while (m_State == GameState.IN_PROGRESS) {
      m_Board.display();
      Log.info(m_CurrentPlayer.getName() + "'s turn (" + m_CurrentPlayer.getMarker() + ")");
      boolean moveMade = false;
      while (!moveMade) {
        Move move = m_CurrentPlayer.makeMove();
        moveMade = m_Board.markCell(move);
        if (!moveMade) {
          Log.error("Cell already taken. Try again.");
        }
      }

      if (m_Board.checkWin(m_CurrentPlayer.getMarker())) {
        m_Board.display();
        m_State = m_CurrentPlayer.getMarker() == Marker.X ? GameState.X_WINS : GameState.O_WINS;
        Log.info("Player " + m_CurrentPlayer.getName() + " wins!");
      } else if (m_Board.isFull()) {
        m_Board.display();
        m_State = GameState.DRAW;
        Log.info("Game is a draw!");
      } else {
        switchPlayer();
      }
    }
  }
  private void sendForfeitMessageToServer(Player currentPlayer) {
    // Send the forfeit message to the server
    if (getGameClient() != null) {
      // Prepare the message you want to send
      String message = m_CurrentPlayer.getName() + " has forfeited the game.";  // Use m_CurrentPlayer

      // Send the forfeit message with the required arguments
      getGameClient().sendMessage(
        message,
        Optional.of("TICTACTOE_FORFEIT"),
        TransmitMode.RELIABLE
                                 );
    } else {
      System.out.println("GameClient is not initialized.");
    }
  }


  public void forfeit() {
    // Set the game state to "forfeit" based on the current player
    if (m_CurrentPlayer.getMarker() == Marker.X) {
      m_State = GameState.O_WINS;  // Opponent wins
    } else {
      m_State = GameState.X_WINS;  // Opponent wins
    }

    // Optionally, notify the server that a Player has forfeited
    System.out.println("Player " + m_CurrentPlayer.getName() + " has forfeited the game. The opponent wins.");

    // Send the forfeit message to the server
    if (getGameClient() != null) {
      Optional<String> message = (m_CurrentPlayer.getName() + " has forfeited the game.").describeConstable();

      // Send the forfeit message with a timestamp or additional information as the third argument.
      TransmitMode timestamp = TransmitMode.valueOf(String.valueOf(System.currentTimeMillis()));  // For example, using the current time as a timestamp
      getGameClient().sendMessage("TICTACTOE_FORFEIT", message, timestamp);
    } else {
      System.out.println("GameClient is not initialized.");
    }

    // Update game status
    sendForfeitMessageToServer(m_CurrentPlayer);
  }

  public void sendMove(int row, int col, char symbol) {
    String message = "TICTACTOE_MOVE|" + row + "|" + col + "|" + symbol;
    getGameClient().sendMessage(message, Optional.of("TICTACTOE_MOVE"), TransmitMode.RELIABLE);
  }

  public Player getCurrentPlayer() {
    return m_CurrentPlayer;
  }

  public GameState getGameState() {
    return m_State;
  }

  public Board getBoard() {
    return m_Board;
  }
}
