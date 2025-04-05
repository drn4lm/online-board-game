package com.omg.profile;

import com.omg.log.Log;
import com.omg.network.GameClient;
import com.omg.network.HandlerComponent;
import com.omg.network.MessageHandler;
import com.omg.network.TransmitMode;
import com.omg.serviceprovider.GameClientService;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.types.Result;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Service responsible for user profile-related operations.
 *
 * @version 1.0.0
 */
@HandlerComponent()
public class ProfileService
{
  /**
   * Registers a new user profile with the given details.
   *
   * @param username    the username for the profile
   * @param displayName the display name for the profile
   * @param bio         a short biography or description
   * @return a successful Result if registration is done, or a failure Result with
   *         a reason message
   */
  public static Result<Void> registerProfile(String username)
  {
    if (username == null || username.isEmpty())
    {
      return Result.failure("Username cannot be empty.");
    }

    GameClient gameClient = ServiceProvider.getInstance().getService(GameClientService.class).getGameClient();

    Map<String, Object> jsonContent = new HashMap<>();
    jsonContent.put("username", username);

    Map<String, Object> response = gameClient.sendMessage(jsonContent, Optional.of("registerProfile"), TransmitMode.RELIABLE).join();
    Log.info("Profile Register Content: " + response);

    if (response.get("status").equals("failed"))
    {
      return Result.failure((String) response.get("message"));
    }
    return Result.success();
  }

  /**
   * Server-side handler for profile registration.
   *
   * @param content the received content containing profile data
   * @param result  the map to be populated with the response status and message
   * @return a successful Result after processing the registration
   */
  @MessageHandler("registerProfile")
  private static Result<Void> serverRegisterProfile(Map<String, Object> content, Map<String, Object> result)
  {
    // Validate incoming content (ensure "username", "displayName", etc. exist)
    if (!content.containsKey("username") || !content.containsKey("displayName"))
    {
      result.put("status", "failed");
      result.put("message", "Required fields are missing.");
      return Result.success();
    }

    // Simulate saving the profile (e.g., storing in a database)
    // If saving succeeds:
    result.put("status", "succeeded");
    return Result.success();
  }
}
