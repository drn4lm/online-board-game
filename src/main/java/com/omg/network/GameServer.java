package com.omg.network;

import com.omg.log.Log;
import com.omg.types.Result;
import com.omg.types.ResultEnum;
import com.omg.utils.JSONParser;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.nio.charset.*;
import java.util.Iterator;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

/*
 * @version 1.0.0
 */
public class GameServer
{
  private final int     m_uiPort;
  private final Charset m_Charset = StandardCharsets.UTF_8;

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
   * A rudimentary JSON serializer for simple cases.
   */
  private String toJson(Object obj)
  {
    if (obj == null)
      return "null";

    if (obj instanceof String)
      return "\"" + obj + "\"";

    if (obj instanceof Number || obj instanceof Boolean)
      return obj.toString();

    if (obj instanceof Map)
    {
      StringBuilder sb    = new StringBuilder("{");
      boolean       first = true;

      for (Object entryObj : ((Map<?, ?>) obj).entrySet())
      {
        Map.Entry<?, ?> entry = (Map.Entry<?, ?>) entryObj;
        if (!first)
          sb.append(",");
        sb.append(toJson(entry.getKey().toString()));
        sb.append(":");
        sb.append(toJson(entry.getValue()));
        first = false;
      }
      sb.append("}");
      return sb.toString();
    }
    if (obj instanceof Iterable<?>)
    {
      StringBuilder sb    = new StringBuilder("[");
      boolean       first = true;

      for (Object item : (Iterable<?>) obj)
      {
        if (!first)
          sb.append(",");
        sb.append(toJson(item));
        first = false;
      }
      sb.append("]");
      return sb.toString();
    }
    return "\"" + obj.toString() + "\"";
  }

  /**
   * Starts the server. In case of an unrecoverable error, a failure Result is
   * returned.
   */
  public Result start()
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

            // Process complete JSON messages (each terminated with a newline).
            String sStringAccumulation = attach.messageAccum.toString();
            int    uiNewlineIndex;
            while ((uiNewlineIndex = sStringAccumulation.indexOf("\n")) != -1)
            {
              String sLine = sStringAccumulation.substring(0, uiNewlineIndex).trim();

              if (!sLine.isEmpty())
              {
                Log.info("Server received JSON: " + sLine);

                // Parse the JSON message.
                Object parsed = new JSONParser(sLine).parse();
                if (!(parsed instanceof Map))
                {
                  Log.warn("Invalid JSON message structure.");
                } else
                {
                  Map<String, Object> messageMap = (Map<String, Object>) parsed;
                  String              messageId  = (String) messageMap.get("messageId");
                  Object              content    = messageMap.get("content");

                  // For our demo, generate a simple acknowledgement.
                  Map<String, Object> responseContent = new HashMap<>();
                  responseContent.put("action", "ack");
                  responseContent.put("originalContent", content);

                  Map<String, Object> responseMap = new HashMap<>();
                  responseMap.put("messageId", messageId);
                  responseMap.put("content", responseContent);

                  String responseJson = toJson(responseMap);
                  // Append a newline as the delimiter.
                  ByteBuffer writeBuffer = m_Charset.encode(responseJson + "\n");
                  clientChannel.write(writeBuffer);
                }
              }
              sStringAccumulation = sStringAccumulation.substring(uiNewlineIndex + 1);
            }
            attach.messageAccum = new StringBuilder(sStringAccumulation);
          }
        }
      }
    } catch (IOException e)
    {
      Log.error("Server encountered an error: " + e.getMessage());
      return new Result(ResultEnum.FAILURE);
    }
    // (Normally unreachable if the server runs indefinitely.)
    // return new Result(ResultEnum.SUCCESS);
  }
}
