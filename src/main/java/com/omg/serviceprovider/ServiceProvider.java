package com.omg.serviceprovider;

import java.util.HashMap;
import java.util.Map;

/**
 * ServiceProvider is a singleton class that provides a centralized registry for
 * managing and accessing service instances. It ensures that services can be
 * stored and retrieved based on their class type.
 *
 * @version 1.0.0
 */
public class ServiceProvider
{
  // Static instance of the ServiceProvider (singleton).
  private static ServiceProvider m_Instance;

  // Map to store registered services.
  private Map<Class<?>, Object> m_Services;

  /**
   * Private constructor to prevent direct instantiation. Initializes the service
   * registry map.
   */
  private ServiceProvider()
  {
    m_Services = new HashMap<>();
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
   * in the registry under its class type.
   *
   * @param <T>             The type of the service.
   * @param serviceClass    The class type of the service.
   * @param serviceInstance The instance of the service.
   */
  public <T> void registerService(Class<T> serviceClass, T serviceInstance)
  {
    m_Services.put(serviceClass, serviceInstance);
  }

  /**
   * Retrieves a registered service instance from the ServiceProvider.
   *
   * @param <T>          The type of the service.
   * @param serviceClass The class type of the service to retrieve.
   * @return The service instance corresponding to the specified class type, or
   *         null if no service is registered for the class type.
   */
  public <T> T getService(Class<T> serviceClass)
  {
    return serviceClass.cast(m_Services.get(serviceClass));
  }
}
