package com.omg.gameframework;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

import com.omg.log.Log;
import com.omg.network.GameClient;
import com.omg.network.TransmitMode;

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
   * The list of game components this game framework is composed of.
   */
  private final List<AbstractGameComponent> m_GameComponents = new ArrayList<>();

  /**
   * The cache of game component requests, mapped by their class type. This is
   * meant to facilitate faster component retrieval.
   */
  private final Map<Class<?>, AbstractGameComponent> m_GameComponentsCache = new HashMap<>();

  /**
   * Indicates whether the framework is currently running.
   * <p>
   * This field is declared as a {@code volatile} {@link AtomicBoolean} to ensure
   * thread-safe updates and visibility across multiple threads.
   * </p>
   */
  private volatile AtomicBoolean m_bIsRunning = new AtomicBoolean(true);

  /**
   * Constructs a {@code GameFramework} with the specified {@link GameClient}.
   *
   * @param gameClient The game client used for server communication.
   */
  protected GameFramework(GameClient gameClient)
  {
    m_GameClient = gameClient;

    initializeGame();

    // Start a new component updater thread.
    new Thread(new ComponentUpdater()).start();
  }

  public GameFramework(GameFramework gameFramework) {
    //TODO Auto-generated constructor stub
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
   * <p>
   * This method ensures that the client is connected to the server before sending
   * the specified message. It utilizes the
   * {@link GameClient#sendMessage(Map, Optional, TransmitMode)} method to handle
   * the actual transmission. The transmission mode determines whether the message
   * is sent reliably with retries or unreliably without retries.
   * </p>
   *
   * @param messageMap A {@code Map<String, Object>} containing the message
   *                   content to be sent to the server. Each entry in the map
   *                   represents a part of the JSON payload.
   * @param mode       A {@link TransmitMode} indicating the transmission mode
   *                   (RELIABLE or UNRELIABLE).
   * @return A {@link CompletableFuture<Map<String, Object>>} representing the
   *         result of the server's response. The future will be completed with
   *         the server's response or exceptionally if an error occurs.
   * @throws IOException If an error occurs while ensuring connection or sending
   *                     the message.
   */
  public CompletableFuture<Map<String, Object>> sendMessageToServer(Map<String, Object> messageMap, TransmitMode mode)
  {
    // Ensure the connection to the server is active.
    ensureReconnection();

    // Send the message using the GameClient instance.
    return m_GameClient.sendMessage(messageMap, Optional.empty(), mode);
  }

  /**
   * Ensures a connection to the server and sends a message using the
   * {@link GameClient}.
   * <p>
   * This method ensures that the client is connected to the server before sending
   * the specified message. It utilizes the
   * {@link GameClient#sendMessage(Map, Optional, TransmitMode)} method to handle
   * the actual transmission. The message content is provided as a structured map,
   * and the message type is supplied as an optional string. The transmission mode
   * determines whether the message is sent reliably with retries or unreliably
   * without retries.
   * </p>
   *
   * @param messageMap A {@code Map<String, Object>} containing the message
   *                   content to be sent to the server. Each entry in the map
   *                   represents a part of the JSON payload.
   * @param sType      A {@code String} specifying the type of the message.
   * @param mode       A {@link TransmitMode} indicating the transmission mode
   *                   (RELIABLE or UNRELIABLE).
   * @return A {@link CompletableFuture<Map<String, Object>>} representing the
   *         result of the server's response. The future will be completed with
   *         the server's response or exceptionally if an error occurs.
   * @throws IOException If an error occurs while ensuring connection or sending
   *                     the message.
   */
  public CompletableFuture<Map<String, Object>> sendMessageWithTypeToServer(Map<String, Object> messageMap, String sType, TransmitMode mode)
  {
    // Ensure the connection to the server is active.
    ensureReconnection();

    // Send the message using the GameClient instance with the specified type.
    return m_GameClient.sendMessage(messageMap, Optional.of(sType), mode);
  }

  /**
   * Returns {@code true} if the game framework has a game component for a
   * specified type.
   *
   * <pre>
   * if (hasGameComponent(Foo.class))
   * {
   *   Log.info(&quot;Game framework has component of type Foo!&quot;);
   * }
   * </pre>
   *
   * @param classReference The class the requested component must extend.
   * @return {@code true} if the requested game component is part of this game
   *         framework.
   */
  public boolean hasGameComponent(Class<?> classReference)
  {
    if (m_GameComponentsCache.containsKey(classReference))
    {
      return true;
    }
    for (AbstractGameComponent gameComponent : m_GameComponents)
    {
      if (classReference.isInstance(gameComponent))
      {
        m_GameComponentsCache.put(classReference, gameComponent);
        return true;
      }
    }
    return false;
  }

  /**
   * Retrieves the game component of the specified type. A type can either be an
   * interface or a class.
   *
   * <p>
   * If more than one game component implements the specified type, the first
   * component that matches the requirements will be returned.
   * </p>
   *
   * <p>
   * This method throws an {@code IllegalArgumentException} in case no component
   * can be found that matches the requested type. This is a deliberate design
   * decision to avoid repetitive checks against {@code null} references. In
   * almost all cases, one can assume that the requested game component must be
   * part of the used game components. If this fails, this is most likely an error
   * condition that should be indicated as fast as possible (<i>fail-fast</i>). In
   * cases where it is not certain that a game component contains a certain type
   * of component, the {@link #hasGameComponent(Class)} method can be used to test
   * this.
   * </p>
   *
   * <p>
   * <strong>Example</strong>
   * </p>
   *
   * <pre>
   * public class FooGameFramework extends GameFramework
   * {
   *   private int m_iCounter = 0;
   *
   *   &#64;Override
   *   public void initializeGame()
   *   {
   *     // Initialize the game component.
   *
   *     // Add example game component.
   *     {
   *       ExampleGameComponent gameComponent = new ExampleGameComponent();
   *
   *       addGameComponent(gameComponent);
   *     }
   *   }
   *
   *   &#64;Override
   *   public void update()
   *   {
   *     ++m_iCounter;
   *
   *     // Retrieve and update Example Game Component.
   *     {
   *       ExampleGameComponent exampleGameComponent = getGameComponent(ExampleGameComponent.class);
   *
   *       exampleGameComponent.setCurrentCounter(m_iCounter);
   *
   *       Log.info("The current counter value is: " + exampleGameComponent.getCurrentCounter());
   *     }
   *   }
   * }
   * </pre>
   *
   * @param <T>            This is the type parameter used to avoid casts,
   *                       irrelevant when calling this method.
   * @param classReference This is the class or interface the requested component
   *                       must implement.
   * @return the game component that implements the specified interface or class.
   * @throws IllegalArgumentException if no game component with the specified type
   *                                  could be found.
   */
  public <T> T getGameComponent(Class<T> classReference) throws IllegalArgumentException
  {
    {
      AbstractGameComponent cachedGameComponent = m_GameComponentsCache.get(classReference);

      if (cachedGameComponent != null)
      {
        return classReference.cast(cachedGameComponent);
      }
    }
    for (AbstractGameComponent gameComponent : m_GameComponents)
    {
      if (classReference.isInstance(gameComponent))
      {
        m_GameComponentsCache.put(classReference, gameComponent);
        return classReference.cast(gameComponent);
      }
    }

    throw new IllegalArgumentException(String.format("Game component (%s) not found!", classReference.getName()));
  }

  /**
   * Retrieves a list of all game components of the specified type.
   *
   * <p>
   * <strong>Note: </strong> A new list object will be created each time this
   * method is called. Keep this in mind, in performance critical code.
   * </p>
   *
   * @param <T>            This is the type parameter used to avoid casts, this is
   *                       automatically deduced by the compiler.
   * @param classReference This is the class or interface the requested components
   *                       must implement.
   * @return a list with components of the specified type (may be empty).
   */
  public <T> List<T> getAllGameComponents(Class<T> classReference)
  {
    ArrayList<T> result = new ArrayList<>(m_GameComponents.size());

    for (AbstractGameComponent gameComponent : m_GameComponents)
    {
      if (classReference.isInstance(gameComponent))
      {
        m_GameComponentsCache.put(classReference, gameComponent);
        result.add(classReference.cast(gameComponent));
      }
    }

    return result;
  }

  /**
   * This adds the specified game component to the game framework's components.
   * The game component cannot be added if there is a matching component type
   * already added.
   *
   * @param gameComponent The game component to be added.
   * @throws IllegalArgumentException if the game component already exists.
   */
  public void addGameComponent(AbstractGameComponent gameComponent) throws IllegalArgumentException
  {
    for (AbstractGameComponent component : getAllGameComponents(gameComponent.getClass()))
    {
      if (gameComponent == component)
      {
        throw new IllegalArgumentException(String.format("The game component (%s) is already added.", gameComponent.toString()));
      }
    }
    m_GameComponents.add(gameComponent);
  }

  /*
   * Clears all game components from this game framework.
   */
  public void clearAllGameComponents()
  {
    m_GameComponents.clear();
    m_GameComponentsCache.clear();
  }

  /**
   * Stops the framework by updating the {@link AtomicBoolean}
   * {@code m_bIsRunning} to {@code false}.
   * <p>
   * This method ensures a thread-safe and atomic update to signal all components
   * and threads that the framework should cease operation.
   * </p>
   */
  public void stopFramework()
  {
    m_bIsRunning.set(false); // Atomically update the running state.
  }

  public GameClient getGameClient()
  {
    return m_GameClient;
  }

  /**
   * Abstract method to initialize the game-specific logic.
   * <p>
   * This method must be implemented by subclasses to define the behavior specific
   * to the game.
   */
  public abstract void initializeGame();

  private class ComponentUpdater implements Runnable
  {
    @Override
    public void run()
    {
      while (m_bIsRunning.get())
      {
        // Using AtomicBoolean for thread-safe state checking.
        long uiCurrentTime = System.currentTimeMillis();

        for (int i = 0; i < m_GameComponents.size(); ++i)
        {
          AbstractGameComponent component = m_GameComponents.get(i);

          if (uiCurrentTime % component.getUpdateRateMilliseconds() == 0)
          {
            try
            {
              component.update();
            } catch (Exception e)
            {
              Log.error("Error updating component: " + e.getMessage());
            }
          }
        }

        // Yield time slice. This causes severe delay in time scheduling.
        // try
        // {
        //   Thread.sleep(10); // Prevent busy-waiting.
        // } catch (InterruptedException e)
        // {
        //   Thread.currentThread().interrupt();
        //   Log.error("ComponentUpdater interrupted: " + e.getMessage());
        // }
      }
    }
  }
}
