package com.omg.serviceprovider;

import com.omg.network.GameClient;

public class GameClientService
{
  private static GameClientService m_Instance;
  private static GameClient        m_GameClient;

  private GameClientService()
  {
    ServiceProvider.getInstance().registerService(GameClientService.class, this);
  }

  public static synchronized GameClientService getInstance()
  {
    if (m_Instance == null)
    {
      m_Instance = new GameClientService();
    }
    return m_Instance;
  }

  public void setGameClient(GameClient gameClient)
  {
    m_GameClient = gameClient;
  }

  public GameClient getGameClient()
  {
    return m_GameClient;
  }
}
