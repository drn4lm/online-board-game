package com.omg.gameframework;

import java.util.concurrent.CompletableFuture;

import com.omg.log.Log;
import com.omg.network.GameClient;

/**
 * Abstract base class for game frameworks that handle server communication and
 * game-specific logic.
 *
 * @version 1.0.0
 */
public abstract class GameFramework
{
  /**
   * The {@link GameClient} used for server communication.
   */
  private final GameClient m_GameClient;

  /**
   * Constructs a {@code GameFramework} with the specified {@link GameClient}.
   *
   * @param gameClient The game client used for server communication.
   */
  public GameFramework(GameClient gameClient)
  {
    m_GameClient = gameClient;
  }

  /**
   * Ensures the {@link GameClient} is connected to the server.
   * <p>
   * If the client is not running, it attempts to reconnect to the server,
   * retrying every 5 seconds until successful.
   * <p>
   * <strong>Note:</strong> This method does not disconnect from the server; it
   * only ensures that the connection is active.
   */
  public void ensureReconnection()
  {
    if (!m_GameClient.isRunning())
    {
      Log.info("Reconnecting to server...");

      while (!m_GameClient.connect().succeeded())
      {
        try
        {
          Thread.sleep(5000); // Retry after 5 seconds
        } catch (InterruptedException e)
        {
          Log.error("Reconnection interrupted: " + e.getMessage());
          Thread.currentThread().interrupt();
        }
      }
    }
  }

  /**
   * Ensures a connection to the server and sends a message using the
   * {@link GameClient}.
   *
   * @param sMessage The message to send to the server.
   * @return A {@link CompletableFuture} representing the result of the server
   *         response.
   */
  public CompletableFuture<Object> sendMessageToServer(String sMessage)
  {
    ensureReconnection();
    return m_GameClient.sendMessage(sMessage);
  }

  /**
   * Abstract method to initialize the game-specific logic.
   * <p>
   * This method must be implemented by subclasses to define the behavior specific
   * to the game.
   */
  public abstract void initializeGame();
}
