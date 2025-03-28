package com.omg.network;

import com.omg.log.Log;
import com.omg.types.Result;
import com.omg.types.ResultEnum;
import com.omg.utils.JSONParser;
import com.omg.utils.NetworkUtilities;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.nio.charset.*;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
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
            // Process incoming data.
            SocketChannel    clientChannel = (SocketChannel) key.channel();
            ClientAttachment attach        = (ClientAttachment) key.attachment();

            int bytesRead = clientChannel.read(attach.readBuffer);
            if (bytesRead == -1)
            {
              Log.info("Client disconnected.");
              clientChannel.close();
              continue;
            }

            attach.readBuffer.flip();
            String sReceived = m_Charset.decode(attach.readBuffer).toString();
            attach.readBuffer.clear();
            attach.messageAccum.append(sReceived);

            try
            {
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
            } catch (Exception e)
            {
              Log.error(e.getMessage());
            }
          }
        }
      }
    } catch (IOException e)
    {
      Log.error("Server encountered an error: " + e.getMessage());
      return new Result<>(ResultEnum.FAILURE);
    }
    // (Normally unreachable if the server runs indefinitely.)
    // return new Result(ResultEnum.SUCCESS);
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
    m_MessageHandlers.computeIfAbsent(sType, k -> new ArrayList<>()).add(handler);
  }

  /**
   * Registers a Function handler for a specific message type.
   *
   * @param sType   The message type (string).
   * @param handler The Function callback to execute.
   */
  public <T, R> void registerHandler(String sType, Function<T, R> handler)
  {
    m_MessageHandlers.computeIfAbsent(sType, k -> new ArrayList<>()).add(handler);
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
      return new Result<>(handlers.remove(handler));
    }

    return new Result<>(ResultEnum.FAILURE); // Handler or type does not exist.
  }
}
