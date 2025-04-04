package com.omg.network;

import com.omg.log.Log;
import com.omg.types.Result;
import com.omg.utils.JSONParser;
import com.omg.utils.NetworkUtilities;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.nio.charset.*;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

/*
 * @version 1.0.0
 */
public class GameServer
{
  private final int         m_uiPort;
  private final Charset     m_Charset             = StandardCharsets.UTF_8;
  private final Set<String> m_ProcessedMessageIds = ConcurrentHashMap.newKeySet();

  // Map tracking message handlers keyed by message type.
  private final ConcurrentMap<String, List<Object>> m_MessageHandlers = new ConcurrentHashMap<>();

  // Cache instance per handler class.
  Map<Class<?>, Object> m_HandlerInstanceCache = new HashMap<>();

  public GameServer(int uiPort)
  {
    m_uiPort = uiPort;
  }

  // Container holding per‑client data.
  private static class ClientAttachment
  {
    ByteBuffer    readBuffer   = ByteBuffer.allocate(1024);
    StringBuilder messageAccum = new StringBuilder();
  }

  /**
   * Starts the server. In case of an unrecoverable error, a failure Result is
   * returned.
   */
  public Result<Void> start()
  {
    try (Selector selector = Selector.open(); ServerSocketChannel serverChannel = ServerSocketChannel.open())
    {
      serverChannel.bind(new InetSocketAddress(m_uiPort));
      serverChannel.configureBlocking(false);
      serverChannel.register(selector, SelectionKey.OP_ACCEPT);

      Log.info("Game Server listening on port " + m_uiPort);

      while (true)
      {
        // Blocks until an event is available.
        selector.select();
        Set<SelectionKey>      selectedKeys = selector.selectedKeys();
        Iterator<SelectionKey> iter         = selectedKeys.iterator();

        while (iter.hasNext())
        {
          SelectionKey key = iter.next();
          iter.remove();

          if (key.isAcceptable())
          {
            // Accept a new connection.
            ServerSocketChannel ssc           = (ServerSocketChannel) key.channel();
            SocketChannel       clientChannel = ssc.accept();
            clientChannel.configureBlocking(false);
            ClientAttachment attach = new ClientAttachment();
            clientChannel.register(selector, SelectionKey.OP_READ, attach);
            Log.info("Accepted connection from " + clientChannel.getRemoteAddress());
          } else if (key.isReadable())
          {
            try
            {
              // Process incoming data.
              SocketChannel    clientChannel = (SocketChannel) key.channel();
              ClientAttachment attach        = (ClientAttachment) key.attachment();

              int uiBytesRead = clientChannel.read(attach.readBuffer);
              if (uiBytesRead == -1)
              {
                Log.info("Client disconnected.");
                attach.readBuffer.clear();
                attach.messageAccum.setLength(0);
                key.cancel();
                clientChannel.close();
                continue;
              }

              attach.readBuffer.flip();
              String sReceived = m_Charset.decode(attach.readBuffer).toString();
              attach.readBuffer.clear();
              attach.messageAccum.append(sReceived);

              // Process complete JSON messages (each terminated with a newline).
              String sStringAccumulation = attach.messageAccum.toString();
              int    uiNewlineIndex;
              while ((uiNewlineIndex = sStringAccumulation.indexOf("\n")) != -1)
              {
                String sLine = sStringAccumulation.substring(0, uiNewlineIndex).trim();

                if (!sLine.isEmpty())
                {
                  Log.info("Server received JSON: " + NetworkUtilities.prettyPrintJson(sLine));

                  // Parse the JSON message.
                  Object parsed = new JSONParser(sLine).parse();
                  if (parsed instanceof Map)
                  {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> messageMap = (Map<String, Object>) parsed;

                    processMessage(clientChannel, messageMap);
                  } else
                  {
                    Log.warn("Invalid JSON message structure.");
                  }
                }
                sStringAccumulation = sStringAccumulation.substring(uiNewlineIndex + 1);
              }
              attach.messageAccum = new StringBuilder(sStringAccumulation);
            } catch (SocketException e)
            {
              Log.error("Socket error: Connection reset by client. Cleaning up resources.");
              key.cancel(); // Cancel the key to avoid processing invalid data.
              try
              {
                key.channel().close(); // Close the channel safely.
              } catch (IOException closeException)
              {
                Log.error("Failed to close channel: " + closeException.getMessage());
              }
            } catch (IOException e)
            {
              Log.error("IO error while processing client: " + e.getMessage());
              key.cancel();
              try
              {
                key.channel().close();
              } catch (IOException closeException)
              {
                Log.error("Failed to close channel: " + closeException.getMessage());
              }
            } catch (Exception e)
            {
              Log.error(e.getMessage());
            }
          }
        }
      }
    } catch (Exception e)
    {
      e.printStackTrace();
      return Result.failure("Server encountered an error: " + e.getMessage());
    }
    // (Normally unreachable if the server runs indefinitely.)
    // return Result.success();
  }

  /**
   * Processes a message received from a client and handles it appropriately.
   * <p>
   * This method ensures that duplicate messages are ignored and marks each unique
   * message as processed. It employs a cache mechanism to prevent memory growth
   * by removing older message IDs. Based on the "type" field in the message, it
   * resolves and invokes the appropriate handlers (Runnable or Function). After
   * processing, the method generates a response and sends it back to the client
   * through the provided {@link SocketChannel}.
   * </p>
   *
   * @param clientChannel A {@link SocketChannel} representing the connection to
   *                      the client.
   * @param messageMap    A {@code Map<String, Object>} containing the message
   *                      details, including fields such as "messageId", "type",
   *                      and "content".
   * @throws IOException If an error occurs while writing the response to the
   *                     client.
   */
  @SuppressWarnings("unchecked")
  private void processMessage(SocketChannel clientChannel, Map<String, Object> messageMap) throws IOException
  {
    String sMessageId = (String) messageMap.get("messageId");

    // Check if this message has already been processed.
    if (m_ProcessedMessageIds.contains(sMessageId))
    {
      Log.warn("Duplicate message received. Ignoring: " + sMessageId);
      return;
    }

    // Mark this message as processed.
    m_ProcessedMessageIds.add(sMessageId);

    // Remove older message IDs to prevent memory growth.
    if (m_ProcessedMessageIds.size() > 1024)
    {
      // Arbitrary cache size.
      Iterator<String> iterator = m_ProcessedMessageIds.iterator();
      for (int i = 0; i < 128; ++i)
      {
        if (iterator.hasNext())
        {
          iterator.next();
          iterator.remove();
        } else
        {
          break;
        }
      }
    }

    // Handle the "type" field to resolve and invoke handlers.
    String              sType           = (String) messageMap.get("type");
    Map<String, Object> content         = (Map<String, Object>) messageMap.get("content");
    Map<String, Object> responseContent = new HashMap<>();

    List<Map<String, Object>> functionArguments = new ArrayList<>();
    functionArguments.add(content);
    functionArguments.add(responseContent);

    if (sType != null)
    {
      List<Object> handlers = m_MessageHandlers.getOrDefault(sType, new ArrayList<>());
      for (Object handler : handlers)
      {
        if (handler instanceof Runnable)
        {
          ((Runnable) handler).run(); // Execute Runnable.
        } else if (handler instanceof Function)
        {
          if (((Function<List<Map<String, Object>>, Result<Void>>) handler).apply(functionArguments).failed())
          {
            Log.error("Function handler failed to resolve response.");
          }
        } else
        {
          Log.warn("Unsupported handler type: " + handler.getClass().getName());
        }
      }
    }

    Map<String, Object> responseMap = new HashMap<>();
    responseMap.put("messageId", sMessageId);
    responseMap.put("content", responseContent);
    if (sType != null)
    {
      responseMap.put("type", sType);
    }

    String     sResponseJson = NetworkUtilities.toJson(responseMap) + "\n";
    ByteBuffer writeBuffer   = m_Charset.encode(sResponseJson);
    clientChannel.write(writeBuffer);
  }

  /**
   * Registers a Runnable handler for a specific message type.
   *
   * @param sType   The message type (string).
   * @param handler The Runnable callback to execute.
   */
  public void registerHandler(String sType, Runnable handler)
  {
    m_MessageHandlers.computeIfAbsent(sType, _ -> new ArrayList<>()).add(handler);
  }

  /**
   * Registers a Function handler for a specific message type.
   *
   * @param sType   The message type (string).
   * @param handler The Function callback to execute.
   */
  public <T, R> void registerHandler(String sType, Function<T, R> handler)
  {
    m_MessageHandlers.computeIfAbsent(sType, _ -> new ArrayList<>()).add(handler);
  }

  /**
   * Removes a specific handler for a message type.
   *
   * @param sType   The message type (string).
   * @param handler The handler to remove (Runnable or Function).
   * @return true if the handler was successfully removed, false otherwise.
   */
  public Result<Void> removeHandler(String sType, Object handler)
  {
    List<Object> handlers = m_MessageHandlers.get(sType);

    if (handlers != null)
    {
      return Result.toResult(handlers.remove(handler));
    }

    return Result.failure("Handler or type does not exist.");
  }

  /**
   * Scans the given package (file-based only) for classes, looks for methods
   * annotated with @MessageHandler, and then registers them. For non‑static
   * methods, it instantiates the declaring class exactly once.
   *
   * @param sPackageName the package in which to search for handler classes.
   */
  public void registerAnnotatedHandlersRaw(String sPackageName)
  {
    try
    {
      // Get all classes within the package.
      Set<Class<?>> classes = getClasses(sPackageName);

      for (Class<?> clazz : classes)
      {
        // We restrict this to classes annotated with @HandlerComponent.
        if (!clazz.isAnnotationPresent(HandlerComponent.class))
        {
          continue;
        }

        // Now iterate over every method to find our MessageHandler methods.
        for (Method method : clazz.getDeclaredMethods())
        {
          if (method.isAnnotationPresent(MessageHandler.class))
          {
            MessageHandler annotation   = method.getAnnotation(MessageHandler.class);
            String         sMessageType = annotation.value();

            boolean bIsStatic = Modifier.isStatic(method.getModifiers());
            // Object instance = null;
            final AtomicReference<Object> instance = new AtomicReference<>(null);

            // For non-static methods, instantiate once per class.
            if (!bIsStatic)
            {
              if (m_HandlerInstanceCache.containsKey(clazz))
              {
                instance.set(m_HandlerInstanceCache.get(clazz));
                // instance = m_HandlerInstanceCache.get(clazz);
              } else
              {
                try
                {
                  // instance = clazz.getDeclaredConstructor().newInstance();
                  instance.set(clazz.getDeclaredConstructor().newInstance());
                  m_HandlerInstanceCache.put(clazz, instance.get());
                } catch (Exception e)
                {
                  Log.error(String.format("Failed to instantiate handler class: %s, %s", clazz.getName(), e));
                  continue;
                }
              }
            }

            // Make the method accessible if it isn't public.
            if (!bIsStatic && !method.canAccess(instance))
            {
              method.setAccessible(true);
            } else
            {
              method.setAccessible(true);
            }

            // Wrap the method invocation into a lambda compatible with our handler
            // interface:
            @SuppressWarnings("unchecked")
            Function<List<Map<String, Object>>, Result<Void>> handler = params ->
            {
              try
              {
                Object result = method.invoke(instance, params.get(0), params.get(1));
                if (result instanceof Result)
                {
                  return (Result<Void>) result;
                }
              } catch (Exception e)
              {
                Log.error(String.format("Error invoking handler method: %s, %s", method.getName(), e));
              }
              // Default to SUCCESS if nothing else is returned.
              return Result.success();
            };

            // Register this handler.
            registerHandler(sMessageType, handler);
            Log.info("Registered raw annotated handler for message type: " + sMessageType + " using method: " + method.getName() + " from class " + clazz.getName());
          }
        }
      }
    } catch (Exception e)
    {
      Log.error("Error scanning package for annotated handlers: " + e);
    }
  }

  /**
   * Recursively finds all classes in a given directory and subdirectories.
   *
   * @param directory    the base directory.
   * @param sPackageName the package name for classes found inside the base
   *                     directory.
   * @return a Set of Classes.
   */
  private static Set<Class<?>> findClasses(File directory, String sPackageName) throws ClassNotFoundException
  {
    Set<Class<?>> classes = new HashSet<>();
    if (!directory.exists())
      return classes;

    File[] files = directory.listFiles();
    if (files == null)
      return classes;

    for (File file : files)
    {
      if (file.isDirectory())
      {
        classes.addAll(findClasses(file, sPackageName + "." + file.getName()));
      } else if (file.getName().endsWith(".class"))
      {
        // Remove the .class extension to get the class name.
        String sClassName = sPackageName + '.' + file.getName().substring(0, file.getName().length() - 6);
        classes.add(Class.forName(sClassName));
      }
    }
    return classes;
  }

  /**
   * Retrieves all classes within the given package.
   *
   * @param sPackageName the package name to search in.
   * @return a Set of Classes in the package (file-based only).
   */
  private static Set<Class<?>> getClasses(String sPackageName) throws IOException, ClassNotFoundException
  {
    ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
    assert classLoader != null;

    String           path      = sPackageName.replace('.', '/');
    Enumeration<URL> resources = classLoader.getResources(path);
    Set<File>        dirs      = new HashSet<>();
    while (resources.hasMoreElements())
    {
      URL resource = resources.nextElement();
      // Decode URL (e.g., %20 for spaces) and add to directory set.
      dirs.add(new File(URLDecoder.decode(resource.getFile(), "UTF-8")));
    }

    Set<Class<?>> classes = new HashSet<>();
    for (File directory : dirs)
    {
      classes.addAll(findClasses(directory, sPackageName));
    }
    return classes;
  }
}
