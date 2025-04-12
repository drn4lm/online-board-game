package com.omg.serviceprovider;

/**
 * Represents an abstract service provider that serves as a blueprint for all
 * specific service providers in the application. It contains the functionality
 * to determine whether the provider is operating on the server side or the
 * client side.
 *
 * @version 1.0.0
 */
public abstract class AbstractServiceProvider
{
  /**
   * Boolean indicating whether the service provider operates on the server side.
   * If false, the service provider operates on the client side.
   */
  private boolean m_bIsServerSide;

  /**
   * Constructs an AbstractServiceProvider with the specified side (server-side or
   * client-side).
   *
   * @param bIsServerSide true if the service provider operates on the server
   *                      side, false if it operates on the client side.
   */
  protected AbstractServiceProvider(boolean bIsServerSide)
  {
    m_bIsServerSide = bIsServerSide;
  }

  /**
   * Retrieves whether the service provider operates on the server side.
   *
   * @return true if the service provider operates on the server side, false if it
   *         operates on the client side.
   */
  public boolean isServerSide()
  {
    return m_bIsServerSide;
  }

  /**
   * Sets whether the service provider operates on the server side.
   *
   * @param bIsServerSide true if the service provider operates on the server
   *                      side, false if it operates on the client side.
   */
  public void setServerSide(boolean bIsServerSide)
  {
    m_bIsServerSide = bIsServerSide;
  }
}
