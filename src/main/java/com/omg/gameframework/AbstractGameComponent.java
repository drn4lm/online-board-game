package com.omg.gameframework;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.omg.log.Log;
import com.omg.network.MessageHandler;
import com.omg.types.Result;
import com.omg.types.ResultEnum;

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
   * Data structure to store registrations for cleanup.
   * <p>
   * This structure maintains a list of registered message handlers, allowing for
   * cleanup and management of message-handler mappings.
   * </p>
   */
  private final List<RegisteredHandler> m_RegisteredHandlers = new ArrayList<>();

  /**
   * Inner class representing a registered handler tied to a specific message
   * type.
   * <p>
   * Each {@code RegisteredHandler} instance associates a message type with its
   * corresponding handler object, encapsulating the relationship for ease of
   * management.
   * </p>
   */
  private static class RegisteredHandler
  {
    /** The message type associated with this handler. */
    String m_sMessageType;

    /** The handler object responsible for processing the message type. */
    Object m_Handler;

    /**
     * Constructs a {@code RegisteredHandler} instance with a specified message type
     * and handler object.
     *
     * @param sMessageType The type of message this handler processes.
     * @param handler      The handler object responsible for processing the
     *                     message.
     */
    RegisteredHandler(String sMessageType, Object handler)
    {
      m_sMessageType = sMessageType;
      m_Handler      = handler;
    }
  }

  /**
   * Constructs a new AbstractGameComponent with the specified game framework.
   *
   * @param gameFramework The game framework to associate with this game
   *                      component.
   */
  protected AbstractGameComponent(GameFramework gameFramework)
  {
    m_GameFramework = gameFramework;

    // Automatically register annotated message handlers upon instantiation.
    registerMessageHandlers();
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
   * Scans the subclass for methods annotated with @MessageHandler, wraps them as
   * handlers, registers them with the game server, and stores their references
   * for potential cleanup.
   */
  public void registerMessageHandlers()
  {
    Class<?> clazz = this.getClass();
    for (Method method : clazz.getDeclaredMethods())
    {
      if (method.isAnnotationPresent(MessageHandler.class))
      {
        MessageHandler annotation   = method.getAnnotation(MessageHandler.class);
        String         sMessageType = annotation.value();

        // Make sure the method is accessible (even if it's private/protected).
        if (!method.canAccess(this))
        {
          method.setAccessible(true);
        }

        // Wrap the method invocation in a lambda corresponding to our handler
        // signature.
        @SuppressWarnings("unchecked")
        Function<Map<String, Object>, Result<Void>> handler = jsonMap ->
        {
          try
          {
            Object result = method.invoke(this, jsonMap);
            if (result instanceof Result)
            {
              return (Result<Void>) result;
            }
          } catch (Exception e)
          {
            e.printStackTrace();
            Log.error(String.format("Error invoking handler method: %s, %s", clazz.getName(), e));
          }
          return new Result<>(ResultEnum.FAILURE);
        };

        // Register the handler with the game server.
        m_GameFramework.getGameClient().registerHandler(sMessageType, handler);
        Log.info("Registered message handler for type: " + sMessageType + " using method: " + method.getName() + " from class " + clazz.getName());

        // Store for later cleanup.
        m_RegisteredHandlers.add(new RegisteredHandler(sMessageType, handler));
      }
    }
  }

  /**
   * Unregisters all message handlers that were registered by this component. This
   * should be called when the component is being cleaned up (e.g., shutdown).
   */
  public void cleanupMessageHandlers()
  {
    for (RegisteredHandler registration : m_RegisteredHandlers)
    {
      Result<Void> result = m_GameFramework.getGameClient().removeHandler(registration.m_sMessageType, registration.m_Handler);
      if (result.failed())
      {
        Log.warn("Failed to unregister message handler for type: " + registration.m_sMessageType);
      } else
      {
        Log.info("Unregistered message handler for type: " + registration.m_sMessageType);
      }
    }
    m_RegisteredHandlers.clear();
  }

  /**
   * Updates the state of this game component. This method should be implemented
   * by subclasses to define specific update logic.
   */
  public void update()
  {
  }
}
