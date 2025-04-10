package com.omg.network;

import com.omg.log.Log;
import com.omg.types.Result;
import com.omg.utils.JSONParser;
import com.omg.utils.NetworkUtilities;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.*;
import java.nio.channels.*;
import java.nio.charset.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Function;

/*
 * @version 1.0.0
 */
public class GameClient
{
  private final String     m_sHost;
  private final int        m_uiPort;
  private SocketChannel    m_ClientChannel;
  private Selector         m_ReadSelector;
  private Thread           m_ReadThread;
  private volatile boolean m_bIsRunning = true;
  private final Charset    m_Charset    = StandardCharsets.UTF_8;

  // Map tracking pending responses keyed by message ID.
  private final ConcurrentMap<String, CompletableFuture<Map<String, Object>>> m_PendingResponses = new ConcurrentHashMap<>();
  // Accumulator for incoming data.
  private final StringBuilder m_ReadAccumulator = new StringBuilder();

  // Map tracking message handlers keyed by message type.
  private final ConcurrentMap<String, List<Object>> m_MessageHandlers = new ConcurrentHashMap<>();

  public GameClient(String sHost, int uiPort)
  {
    m_sHost  = sHost;
    m_uiPort = uiPort;
  }

  /**
   * Connects to the server. Returns a Result (SUCCESS or FAILURE).
   */
  public Result<Void> connect()
  {
    try
    {
      m_ClientChannel = SocketChannel.open();
      m_ClientChannel.configureBlocking(false);
      m_ClientChannel.connect(new InetSocketAddress(m_sHost, m_uiPort));

      while (!m_ClientChannel.finishConnect())
      {
        Thread.yield();
      }

      m_ReadSelector = Selector.open();
      m_ClientChannel.register(m_ReadSelector, SelectionKey.OP_READ);

      startReadLoop();

      Log.info("Game Client connected to " + m_sHost + ":" + m_uiPort);
      return Result.success();
    } catch (IOException e)
    {
      return Result.failure("Connection failed: " + e.getMessage());
    }
  }

  private void startReadLoop()
  {
    m_ReadThread = new Thread(() ->
                              {
                                try
                                {
                                  while (m_bIsRunning)
                                  {
                                    if (m_ReadSelector.select(100) > 0)
                                    {
                                      Set<SelectionKey>      selectedKeys = m_ReadSelector.selectedKeys();
                                      Iterator<SelectionKey> iter         = selectedKeys.iterator();

                                      while (iter.hasNext())
                                      {
                                        SelectionKey key = iter.next();
                                        iter.remove();

                                        if (key.isReadable())
                                        {
                                          readFromChannel();
                                        }
                                      }
                                    }
                                  }
                                } catch (IOException e)
                                {
                                  Log.error("Read loop encountered an error: " + e.getMessage());
                                }
                              });
    m_ReadThread.start();
  }

  private void readFromChannel() throws IOException
  {
    ByteBuffer buffer      = ByteBuffer.allocate(1024);
    int        uiBytesRead = m_ClientChannel.read(buffer);
    if (uiBytesRead == -1)
    {
      disconnect();
      return;
    }
    buffer.flip();

    String sData = m_Charset.decode(buffer).toString();
    synchronized (m_ReadAccumulator)
    {
      m_ReadAccumulator.append(sData);

      int newlineIndex;
      while ((newlineIndex = m_ReadAccumulator.indexOf("\n")) != -1)
      {
        String sLine = m_ReadAccumulator.substring(0, newlineIndex).trim();

        processResponse(sLine);
        m_ReadAccumulator.delete(0, newlineIndex + 1);
      }
    }
  }

  /**
   * Processes a JSON response from the server. Expects a JSON object with keys
   * "messageId" and "content". If a matching pending Future is found, it is
   * completed with the response content.
   */
  @SuppressWarnings("unchecked")
  private void processResponse(String sJsonResponse)
  {
    try
    {
      Object parsed = new JSONParser(sJsonResponse).parse();
      if (!(parsed instanceof Map))
      {
        Log.warn("Invalid JSON response structure.");
        return;
      }

      // Handle messageId for pending messages.
      Map<String, Object>                    responseMap = (Map<String, Object>) parsed;
      String                                 sMessageId  = (String) responseMap.get("messageId");
      Map<String, Object>                    content     = (Map<String, Object>) responseMap.get("content");
      CompletableFuture<Map<String, Object>> future      = m_PendingResponses.remove(sMessageId);
      if (future != null)
      {
        future.complete(content);
      } else
      {
        Log.warn("No pending future for messageId: " + sMessageId);
      }

      // Handle "type" for dynamic callbacks.
      String sType = (String) responseMap.get("type");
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
            if (((Function<Map<String, Object>, Result<Void>>) handler).apply(content).failed())
            {
              Log.error("Function handler failed to resolve response.");
            }
          } else
          {
            Log.warn("Unsupported handler type: " + handler.getClass().getName());
          }
        }
      }
    } catch (Exception e)
    {
      Log.error("Error processing JSON response: " + e.getMessage());
    }
  }

  /**
   * Sends a message to the server using a JSON payload.
   * <p>
   * This method constructs a message with a unique message ID, JSON content, and
   * optional type. It uses the specified transmission mode to send the message
   * either reliably with retry logic or unreliably without retries. If the
   * transmission mode is RELIABLE, the message is tracked in
   * {@code m_PendingResponses} to handle retry logic. In case of UNRELIABLE
   * transmission mode, the message is sent only once.
   * </p>
   * <p>
   * The {@code jsonContent} parameter should be a valid JSON string representing
   * the content of the message (e.g.,
   * {"action":"move","player":"player1","position":5}). The {@code sType}
   * parameter provides an optional type for the message.
   * </p>
   *
   * @param jsonContent A {@code Map<String, Object>} containing the JSON payload
   *                    of the message.
   * @param sType       An {@code Optional<String>} representing the type of the
   *                    message, if available.
   * @param mode        A {@code TransmitMode} indicating the transmission mode
   *                    (RELIABLE or UNRELIABLE).
   * @return A {@code CompletableFuture<Map<String, Object>>} that will be
   *         completed with the server's response or completed exceptionally in
   *         case of errors during transmission.
   * @throws IOException If an error occurs while sending the message.
   */
  public CompletableFuture<Map<String, Object>> sendMessage(Map<String, Object> jsonContent, Optional<String> sType, TransmitMode mode)
  {
    CompletableFuture<Map<String, Object>> future = new CompletableFuture<>();
    try
    {
      String              sMessageId = UUID.randomUUID().toString();
      Map<String, Object> messageMap = new HashMap<>();

      messageMap.put("messageId", sMessageId);
      messageMap.put("content", jsonContent);
      if (sType.isPresent())
      {
        messageMap.put("type", sType.get());
      }

      String     sFullMessage = NetworkUtilities.toJson(messageMap) + "\n";
      ByteBuffer buffer       = m_Charset.encode(sFullMessage);

      if (mode == TransmitMode.RELIABLE)
      {
        m_PendingResponses.put(sMessageId, future);

        // Retry logic
        Executors.newSingleThreadScheduledExecutor().scheduleWithFixedDelay(() ->
                                                                            {
                                                                              if (m_PendingResponses.containsKey(sMessageId))
                                                                              {
                                                                                try
                                                                                {
                                                                                  m_ClientChannel.write(buffer.duplicate()); // Resend message.
                                                                                } catch (IOException e)
                                                                                {
                                                                                  future.completeExceptionally(e);
                                                                                }
                                                                              }
                                                                            }, 0, 1, TimeUnit.SECONDS);
      } else
      {
        // For UNRELIABLE, send only once without tracking or retries.
        m_ClientChannel.write(buffer);
        future.complete(null); // Mark it as complete immediately.
      }
    } catch (IOException e)
    {
      future.completeExceptionally(e);
      Log.error("Error sending message: " + e.getMessage());
    }
    return future;
  }

  /**
   * Disconnects from the server and returns a Result (SUCCESS or FAILURE).
   */
  public Result<Void> disconnect()
  {
    try
    {
      m_bIsRunning = false;

      if (m_ClientChannel != null)
      {
        m_ClientChannel.close();
        Log.info("Game Client disconnected.");
      }
      if (m_ReadSelector != null)
      {
        m_ReadSelector.close();
      }
      return Result.success();
    } catch (IOException e)
    {
      return Result.failure("Disconnection failed: " + e.getMessage());
    }
  }

  /*
   * Returns true if the game client is connected to the server and processing
   * requests, false otherwise.
   */
  public boolean isRunning()
  {
    return m_bIsRunning;
  }

  /**
   * Registers a Runnable handler for a specific message type.
   *
   * @param sType   The message type (string).
   * @param handler The callback to execute.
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
}
