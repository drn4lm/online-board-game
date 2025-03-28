package com.omg.gameframework;

/**
 * Represents an abstract game component within the game framework. This class
 * provides base functionality for game components such as managing the
 * associated game framework and update rate.
 *
 * @version 1.0.0
 */
public abstract class AbstractGameComponent
{
  /**
   * The game framework associated with this game component.
   */
  private GameFramework m_GameFramework;

  /**
   * The update rate of this game component, in milliseconds.
   */
  private int m_uiUpdateRateMilliseconds = 150;

  /**
   * Constructs a new AbstractGameComponent with the specified game framework.
   *
   * @param gameFramework The game framework to associate with this game
   *                      component.
   */
  protected AbstractGameComponent(GameFramework gameFramework)
  {
    m_GameFramework = gameFramework;
  }

  /**
   * Gets the game framework associated with this game component.
   *
   * @return The game framework.
   */
  public GameFramework getGameFramework()
  {
    return m_GameFramework;
  }

  /**
   * Sets the game framework associated with this game component.
   *
   * @param gameFramework The game framework to set.
   */
  public void setGameFramework(GameFramework gameFramework)
  {
    this.m_GameFramework = gameFramework;
  }

  /**
   * Gets the update rate in milliseconds for this game component.
   *
   * @return The update rate in milliseconds.
   */
  public int getUpdateRateMilliseconds()
  {
    return m_uiUpdateRateMilliseconds;
  }

  /**
   * Sets the update rate in milliseconds for this game component.
   *
   * @param uiUpdateRateMilliseconds The update rate in milliseconds to set.
   */
  public void setUpdateRateMilliseconds(int uiUpdateRateMilliseconds)
  {
    this.m_uiUpdateRateMilliseconds = uiUpdateRateMilliseconds;
  }

  /**
   * Updates the state of this game component. This method should be implemented
   * by subclasses to define specific update logic.
   */
  public void update()
  {
  }
}
