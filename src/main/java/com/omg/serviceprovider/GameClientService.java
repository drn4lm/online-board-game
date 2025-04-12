package com.omg.serviceprovider;

import java.util.Optional;

import com.omg.network.GameClient;

/**
 * A singleton class that manages the GameClient instance and provides
 * centralized access to it. This service ensures that the GameClient instance
 * is available throughout the application lifecycle.
 *
 * @version 1.0.0
 */
public class GameClientService extends AbstractServiceProvider
{
  // Static instance of GameClientService (singleton).
  private static GameClientService m_Instance;

  // The GameClient instance managed by this service.
  private static Optional<GameClient> m_GameClient;

  /**
   * Private constructor to prevent direct instantiation. This ensures the
   * singleton pattern and registers the instance with the ServiceProvider.
   */
  private GameClientService()
  {
    super(false);
  }

  /**
   * Returns the singleton instance of GameClientService. If the instance does not
   * exist, it is created.
   *
   * @return The singleton instance of GameClientService.
   */
  static synchronized GameClientService getInstance()
  {
    if (m_Instance == null)
    {
      m_Instance = new GameClientService();
    }
    return m_Instance;
  }

  /**
   * Sets the GameClient instance to be managed by this service.
   *
   * @param gameClient The GameClient instance to manage.
   */
  public void setGameClient(GameClient gameClient)
  {
    m_GameClient = Optional.of(gameClient);
  }

  /**
   * Retrieves the GameClient instance managed by this service.
   *
   * @return The GameClient instance, or {@code null} if no GameClient is set.
   */
  public Optional<GameClient> getGameClient()
  {
    return m_GameClient;
  }
}
