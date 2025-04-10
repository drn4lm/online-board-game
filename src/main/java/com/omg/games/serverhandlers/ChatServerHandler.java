package com.omg.games.serverhandlers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.omg.games.components.ChatComponent;
import com.omg.network.HandlerComponent;
import com.omg.network.MessageHandler;
import com.omg.types.Result;

@HandlerComponent()
public class ChatServerHandler
{
  @MessageHandler("[Chat-Message]")
  private static Result<Void> serverReceiveChatMessage(Map<String, Object> content, Map<String, Object> result)
  {
    if (!content.containsKey("username"))
    {
      result.put("status", "failed");
      result.put("message", "No chat username provided.");
      return Result.success();
    }
    if (!content.containsKey("chatmessage"))
    {
      result.put("status", "failed");
      result.put("message", "No chat message provided.");
      return Result.success();
    }
    if (!content.containsKey("roomid"))
    {
      result.put("status", "failed");
      result.put("message", "No chat room ID provided.");
      return Result.success();
    }

    // TODO(Networking): Store the chat message for a specific room ID.

    String sUsername    = (String) content.get("username");
    String sChatMessage = (String) content.get("chatmessage");
    String sRoomID      = (String) content.get("roomid");

    // Filter chat message
    String sFilteredMessage = ChatComponent.filterChatMessage(sChatMessage);

    // TODO(Networking): Insert message to the per-room chat.

    result.put("status", "success");

    return Result.success();
  }

  @MessageHandler("[Chat-Update]")
  private static Result<Void> serverUpdateChatMessages(Map<String, Object> content, Map<String, Object> result)
  {
    if (!content.containsKey("roomid"))
    {
      result.put("status", "failed");
      result.put("message", "No chat room ID provided.");
      return Result.success();
    }
    if (!content.containsKey("cursor"))
    {
      result.put("status", "failed");
      result.put("message", "No chat cursor provided.");
      return Result.success();
    }

    List<List<String>> chatMessages = new ArrayList<>();

    // Fill the chat messages using the cursor as the starting point. In general, we
    // return the chat messages in [0, chat message count].

    result.put("messages", chatMessages);

    return Result.success();
  }
}
