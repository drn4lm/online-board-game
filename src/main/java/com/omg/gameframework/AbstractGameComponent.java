package com.omg.gameframework;

/*
 * @version 1.0.0
 */
public abstract class AbstractGameComponent
{
  private GameFramework m_GameFramework;

  protected AbstractGameComponent(GameFramework gameFramework)
  {
    m_GameFramework = gameFramework;
  }

  public GameFramework getGameFramework()
  {
    return m_GameFramework;
  }
}
