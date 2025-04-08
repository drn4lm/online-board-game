package com.omg.games.serverhandlers;

import com.omg.games.matchmaking.MatchmakingManager;
import com.omg.network.HandlerComponent;
import com.omg.network.MessageHandler;
import com.omg.profile.User;
import com.omg.types.Result;
import com.omg.usermanagement.UserDatabase;

import java.util.Map;
import java.util.Optional;

@HandlerComponent
public class MatchmakingServerHandler
{
  /**
   *
   * @param content Content of message
   * @param result Results
   * @return Result ENUM
   */
  @MessageHandler("[Join-Queue]")
  private static Result<Void> handleJoinQueue(Map<String, Object> content, Map<String, Object> result)
  {
    if (!content.containsKey("username")) {
      result.put("status", "failed");
      result.put("message", "No user provided.");
      return Result.success();
    }
    if (!content.containsKey("skillLevel")) {
      result.put("status", "failed");
      result.put("message", "No skill level provided.");
      return Result.success();
    }

    String sUsername            = (String)content.get("username");
    int sSkillLevel             = (int)content.get("skillLevel");
    UserDatabase db             = UserDatabase.getInstance();
    Optional<User> userOptional = db.findByUsername(sUsername).getValue();
    User sUser                  = userOptional.get();

    //Add user to queue

    return Result.success();
  }

  /**
   *
   * @param content Content of message
   * @param result Results
   * @return Result ENUM
   */
  @MessageHandler("[Leave-Queue]")
  private static Result<Void> handleLeaveQueue(Map<String, Object> content, Map<String, Object> result)
  {
    if (!content.containsKey("username")) {
      result.put("status", "failed");
      result.put("message", "No username provided.");
      return Result.success();
    }

    String sUsername = (String) content.get("username");
    UserDatabase   db     = UserDatabase.getInstance();
    Optional<User> userOptional   = db.findByUsername(sUsername).getValue();

    if (!userOptional.isPresent()) {
      result.put("status", "failed");
      result.put("message", "User not found.");
      return Result.success();
    }

    User user = userOptional.get();

    return Result.success();
  }

//@MessageHandler("[Create-Room]")

    //TODO @MessageHandler

}
