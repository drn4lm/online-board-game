package com.omg.serviceprovider;

import com.omg.network.GameClient;

/**
 * A singleton class that manages the GameClient instance and provides
 * centralized access to it. This service is automatically registered to the
 * ServiceProvider upon creation.
 *
 * @version 1.0.0
 */
public class GameClientService
{
  // Static instance of GameClientService (singleton).
  private static GameClientService m_Instance;

  // GameClient instance managed by this service.
  private static GameClient m_GameClient;

  /**
   * Private constructor to prevent direct instantiation. Registers this singleton
   * instance with the ServiceProvider.
   */
  private GameClientService()
  {
    ServiceProvider.getInstance().registerService(GameClientService.class, this);
  }

  /**
   * Returns the singleton instance of GameClientService. If the instance does not
   * exist, it is created.
   *
   * @return The singleton instance of GameClientService.
   */
  public static synchronized GameClientService getInstance()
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
    m_GameClient = gameClient;
  }

  /**
   * Retrieves the GameClient instance managed by this service.
   *
   * @return The GameClient instance, or null if no GameClient is set.
   */
  public GameClient getGameClient()
  {
    return m_GameClient;
  }
}
