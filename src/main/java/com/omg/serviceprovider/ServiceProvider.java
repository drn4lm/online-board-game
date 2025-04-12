package com.omg.serviceprovider;

import java.util.HashMap;
import java.util.Map;

import com.omg.entrypoint.MainApplication;
import com.omg.profile.User;

/**
 * A singleton class that provides a centralized registry for managing and
 * accessing service instances. This class ensures that services can be stored
 * and retrieved based on their class type, facilitating modular and reusable
 * components.
 *
 * @version 1.0.0
 */
public class ServiceProvider
{
  // Static instance of the ServiceProvider (singleton).
  private static ServiceProvider m_Instance;

  // Map to store registered services, keyed by their class type.
  private final Map<Class<?>, Object> m_Services;

  /**
   * Private constructor to prevent direct instantiation. Initializes the service
   * registry map and registers known services.
   */
  private ServiceProvider()
  {
    m_Services = new HashMap<>();

    // Automatically register known services.
    if (GameClientService.getInstance().isServerSide() == MainApplication.s_bIsServer)
    {
      registerService(GameClientService.class, GameClientService.getInstance());
    }
    if (UserService.getInstance().isServerSide() == MainApplication.s_bIsServer)
    {
      registerService(UserService.class, UserService.getInstance());
    }
    if (MatchmakingService.getInstance().isServerSide() == MainApplication.s_bIsServer)
    {
      registerService(MatchmakingService.class, MatchmakingService.getInstance());
    }
    if (MatchHistoryService.getInstance().isServerSide() == MainApplication.s_bIsServer)
    {
      registerService(MatchHistoryService.class, MatchHistoryService.getInstance());
    }
  }

  /**
   * Returns the singleton instance of the ServiceProvider. If the instance does
   * not exist, it is created.
   *
   * @return The singleton instance of ServiceProvider.
   */
  public static synchronized ServiceProvider getInstance()
  {
    if (m_Instance == null)
    {
      m_Instance = new ServiceProvider();
    }
    return m_Instance;
  }

  /**
   * Registers a service instance with the ServiceProvider. The service is stored
   * in the registry under its class type. If a service of the same type is
   * already registered, it will be replaced.
   *
   * @param <T>             The type of the service.
   * @param serviceClass    The class type of the service.
   * @param serviceInstance The instance of the service.
   */
  private <T> void registerService(Class<T> serviceClass, T serviceInstance)
  {
    m_Services.put(serviceClass, serviceInstance);
  }

  /**
   * Retrieves a registered service instance from the ServiceProvider.
   *
   * @param <T>          The type of the service.
   * @param serviceClass The class type of the service to retrieve.
   * @return The service instance corresponding to the specified class type, or
   *         {@code null} if no service is registered for the class type.
   */
  public <T> T getService(Class<T> serviceClass)
  {
    return serviceClass.cast(m_Services.get(serviceClass));
  }
}
