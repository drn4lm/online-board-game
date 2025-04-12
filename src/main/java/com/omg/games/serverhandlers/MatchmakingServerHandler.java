package com.omg.games.serverhandlers;

import com.omg.games.matchmaking.MatchmakingManager;
import com.omg.games.matchmaking.Room;
import com.omg.log.Log;
import com.omg.network.GameClient;
import com.omg.network.HandlerComponent;
import com.omg.network.MessageHandler;
import com.omg.network.TransmitMode;
import com.omg.profile.User;
import com.omg.types.Result;
import com.omg.usermanagement.UserDatabase;
import com.omg.serviceprovider.GameClientService;
import com.omg.serviceprovider.MatchmakingService;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.serviceprovider.UserService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@HandlerComponent()
public class MatchmakingServerHandler
{
  public static Result<List<Room>> getAllRoomsForGameType(String sGameType)
  {
    Optional<GameClient> gameClient = ServiceProvider.getInstance().getService(GameClientService.class).getGameClient();

    if (gameClient.isPresent())
    {
      Map<String, Object> response = gameClient.get().sendMessage(Map.of("gametype", sGameType), Optional.of("[Get-All-Rooms]"), TransmitMode.RELIABLE).join();

      List<Room> allRooms = new ArrayList<>();
      if (response.get("status").equals("succeeded"))
      {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> roomMaps = (List<Map<String, Object>>) response.get("rooms");

        for (var roomMap : roomMaps)
        {
          Result<Room> roomMapResult = Room.parseRoomMap(roomMap);
          if (roomMapResult.failed())
          {
            return Result.failure(roomMapResult.getErrorMessage());
          }
          allRooms.add(roomMapResult.getValue().get());
        }
        return Result.success(allRooms);
      } else
      {
        return Result.failure((String) response.get("message"));
      }
    }

    return Result.failure("Failed to retrieve all rooms for game type: " + sGameType);
  }

  @MessageHandler("[Get-All-Rooms]")
  private static Result<Void> serverGetAllRoomsForGameType(Map<String, Object> content, Map<String, Object> result)
  {
    if (!content.containsKey("gametype"))
    {
      result.put("status", "failed");
      result.put("message", "No game type provided.");
      return Result.success();
    }

    String             sGameType          = (String) content.get("gametype");
    MatchmakingManager matchmakingManager = getMatchmakingManager(sGameType);
    if (matchmakingManager == null)
    {
      result.put("status", "failed");
      result.put("message", "Invalid game type.");
      return Result.success();
    }

    result.put("status", "succeeded");

    List<Room>                allRooms = matchmakingManager.listRooms();
    List<Map<String, Object>> roomList = new ArrayList<>();
    for (var room : allRooms)
    {
      Result<Map<String, Object>> roomResult = Room.packRoomMap(room);
      if (roomResult.failed())
      {
        result.put("status", "failed");
        result.put("message", roomResult.getErrorMessage());
      }
      roomList.add(roomResult.getValue().get());
    }

    result.put("rooms", roomList);

    return Result.success();
  }

  @MessageHandler("[Join-Queue]")
  private static Result<Void> handleJoinQueue(Map<String, Object> content, Map<String, Object> result)
  {
    if (!content.containsKey("username"))
    {
      result.put("status", "failed");
      result.put("message", "No user provided.");
      return Result.success();
    }
    if (!content.containsKey("skillLevel"))
    {
      result.put("status", "failed");
      result.put("message", "No skill level provided.");
      return Result.success();
    }
    if (!content.containsKey("gameType"))
    {
      result.put("status", "failed");
      result.put("message", "No game type provided.");
      return Result.success();
    }

    String         sUsername    = (String) content.get("username");
    int            sSkillLevel  = (int) content.get("skillLevel");
    String         sGameType    = (String) content.get("gameType");
    UserDatabase   db           = UserDatabase.getInstance();
    Optional<User> userOptional = db.findByUsername(sUsername).getValue();

    if (!userOptional.isPresent())
    {
      result.put("status", "failed");
      result.put("message", "User not found.");
      return Result.success();
    }

    User               user    = userOptional.get();
    MatchmakingManager manager = getMatchmakingManager(sGameType);

    if (manager == null)
    {
      result.put("status", "failed");
      result.put("message", "Invalid game type specified.");
      return Result.success();
    }

    manager.addToMatchmakingQueue(user);
    result.put("status", "success");
    result.put("message", "Added to matchmaking queue.");
    return Result.success();
  }

  @MessageHandler("[Leave-Queue]")
  private static Result<Void> handleLeaveQueue(Map<String, Object> content, Map<String, Object> result)
  {
    if (!content.containsKey("username"))
    {
      result.put("status", "failed");
      result.put("message", "No username provided.");
      return Result.success();
    }
    if (!content.containsKey("gameType"))
    {
      result.put("status", "failed");
      result.put("message", "No game type provided.");
      return Result.success();
    }

    String         sUsername    = (String) content.get("username");
    String         sGameType    = (String) content.get("gameType");
    UserDatabase   db           = UserDatabase.getInstance();
    Optional<User> userOptional = db.findByUsername(sUsername).getValue();

    if (!userOptional.isPresent())
    {
      result.put("status", "failed");
      result.put("message", "User not found.");
      return Result.success();
    }

    User               user    = userOptional.get();
    MatchmakingManager manager = getMatchmakingManager(sGameType);

    if (manager == null)
    {
      result.put("status", "failed");
      result.put("message", "Invalid game type specified.");
      return Result.success();
    }

    manager.removeFromMatchmakingQueue(user);
    result.put("status", "success");
    result.put("message", "Removed from matchmaking queue.");
    return Result.success();
  }

  @SuppressWarnings("unchecked")
  public static Result<Room> createRoom(String sGameType, String sRoomName)
  {
    Optional<GameClient> gameClient = ServiceProvider.getInstance().getService(GameClientService.class).getGameClient();
    Optional<User>       user       = ServiceProvider.getInstance().getService(UserService.class).getUser();

    if (!user.isPresent())
    {
      return Result.failure("No user present.");
    }
    if (gameClient.isPresent())
    {
      Map<String, Object> response = gameClient.get().sendMessage(Map.of("gameType", sGameType, "roomName", sRoomName, "username", user.get().getUsername()), Optional.of("[Create-Room]"), TransmitMode.RELIABLE).join();

      if (response.get("status").equals("succeeded"))
      {
        return Room.parseRoomMap((Map<String, Object>) response.get("room"));
      } else
      {
        return Result.failure((String) response.get("message"));
      }
    }

    return Result.failure("Failed to create matchmaking room: " + sRoomName);
  }

  @MessageHandler("[Create-Room]")
  private static Result<Void> serverCreateRoom(Map<String, Object> content, Map<String, Object> result)
  {
    if (!content.containsKey("username"))
    {
      result.put("status", "failed");
      result.put("message", "No username provided.");
      return Result.success();
    }
    if (!content.containsKey("gameType"))
    {
      result.put("status", "failed");
      result.put("message", "No game type provided.");
      return Result.success();
    }
    if (!content.containsKey("roomName"))
    {
      result.put("status", "failed");
      result.put("message", "No room name provided.");
      return Result.success();
    }

    String sUsername = (String) content.get("username");
    String sGameType = (String) content.get("gameType");
    String sRoomName = (String) content.get("roomName");

    // Get optional capacity parameter, default to 2 if not specified
    int uiCapacity = 2;
    if (content.containsKey("capacity"))
    {
      uiCapacity = (int) content.get("capacity");
      if (uiCapacity < 2)
      {
        result.put("status", "failed");
        result.put("message", "Room capacity must be at least 2.");
        return Result.success();
      }
    }

    // Get user from database
    UserDatabase   db           = UserDatabase.getInstance();
    Optional<User> userOptional = db.findByUsername(sUsername).getValue();
    if (!userOptional.isPresent())
    {
      result.put("status", "failed");
      result.put("message", "User not found.");
      return Result.success();
    }

    // Get matchmaking manager
    MatchmakingManager manager = getMatchmakingManager(sGameType);
    if (manager == null)
    {
      result.put("status", "failed");
      result.put("message", "Invalid game type specified.");
      return Result.success();
    }

    // Create the room
    Result<Room> roomResult = manager.createRoom(sRoomName, uiCapacity);
    if (roomResult.failed())
    {
      result.put("status", "failed");
      result.put("message", roomResult.getErrorMessage());
      return Result.success();
    }

    // Add the creator to the room
    Room         room      = roomResult.getValue().get();
    Result<Void> addResult = manager.joinRoom(room.getRoomId(), userOptional.get());
    if (addResult.failed())
    {
      result.put("status", "failed");
      result.put("message", addResult.getErrorMessage());
      return Result.success();
    }

    Result<Map<String, Object>> roomMapResult = Room.packRoomMap(room);
    if (roomMapResult.failed())
    {
      result.put("status", "failed");
      result.put("message", roomMapResult.getErrorMessage());
      return Result.success();
    }

    // Return success with room details
    result.put("status", "succeeded");
    result.put("room", roomMapResult.getValue().get());
    return Result.success();
  }

  @SuppressWarnings("unchecked")
  public static Result<Room> joinRoom(String sGameType, String sRoomID)
  {
    Optional<GameClient> gameClient = ServiceProvider.getInstance().getService(GameClientService.class).getGameClient();
    Optional<User>       user       = ServiceProvider.getInstance().getService(UserService.class).getUser();

    if (!user.isPresent())
    {
      return Result.failure("No user present.");
    }
    if (gameClient.isPresent())
    {
      Map<String, Object> response = gameClient.get().sendMessage(Map.of("gameType", sGameType, "roomID", sRoomID, "username", user.get().getUsername()), Optional.of("[Join-Room]"), TransmitMode.RELIABLE).join();

      if (response.get("status").equals("succeeded"))
      {
        return Room.parseRoomMap((Map<String, Object>) response.get("room"));
      } else
      {
        return Result.failure((String) response.get("message"));
      }
    }

    return Result.failure("Failed to join matchmaking room with ID: " + sRoomID);
  }

  @MessageHandler("[Join-Room]")
  private static Result<Void> serverJoinRoom(Map<String, Object> content, Map<String, Object> result)
  {
    // Validate required parameters
    if (!content.containsKey("username"))
    {
      result.put("status", "failed");
      result.put("message", "No username provided.");
      return Result.success();
    }
    if (!content.containsKey("gameType"))
    {
      result.put("status", "failed");
      result.put("message", "No game type provided.");
      return Result.success();
    }
    if (!content.containsKey("roomID"))
    {
      result.put("status", "failed");
      result.put("message", "No room ID provided.");
      return Result.success();
    }

    String sUsername = (String) content.get("username");
    String sGameType = (String) content.get("gameType");
    String sRoomId   = (String) content.get("roomID");

    // Get user from database
    UserDatabase   db           = UserDatabase.getInstance();
    Optional<User> userOptional = db.findByUsername(sUsername).getValue();
    if (!userOptional.isPresent())
    {
      result.put("status", "failed");
      result.put("message", "User not found.");
      return Result.success();
    }

    // Get appropriate matchmaking manager
    MatchmakingManager manager = getMatchmakingManager(sGameType);
    if (manager == null)
    {
      result.put("status", "failed");
      result.put("message", "Invalid game type specified.");
      return Result.success();
    }

    // Join the room
    Result<Void> joinResult = manager.joinRoom(sRoomId, userOptional.get());
    if (joinResult.failed())
    {
      result.put("status", "failed");
      result.put("message", joinResult.getErrorMessage());
      return Result.success();
    }

    // Get room details for response
    Room room = manager.getRoom(sRoomId);
    if (room == null)
    {
      result.put("status", "failed");
      result.put("message", "Room not found.");
      return Result.success();
    }

    Result<Map<String, Object>> roomMapResult = Room.packRoomMap(room);
    if (roomMapResult.failed())
    {
      result.put("status", "failed");
      result.put("message", roomMapResult.getErrorMessage());
      return Result.success();
    }

    // Return success with room details
    result.put("status", "succeeded");
    result.put("room", roomMapResult.getValue().get());
    return Result.success();
  }

  @MessageHandler("[Leave-Room]")
  private static Result<Void> serverLeaveRoom(Map<String, Object> content, Map<String, Object> result)
  {
    // Validate required parameters
    if (!content.containsKey("username"))
    {
      result.put("status", "failed");
      result.put("message", "No username provided.");
      return Result.success();
    }
    if (!content.containsKey("gameType"))
    {
      result.put("status", "failed");
      result.put("message", "No game type provided.");
      return Result.success();
    }
    if (!content.containsKey("roomId"))
    {
      result.put("status", "failed");
      result.put("message", "No room ID provided.");
      return Result.success();
    }

    String sUsername = (String) content.get("username");
    String sGameType = (String) content.get("gameType");
    String sRoomId   = (String) content.get("roomId");

    // Get user from database
    UserDatabase   db           = UserDatabase.getInstance();
    Optional<User> userOptional = db.findByUsername(sUsername).getValue();
    if (!userOptional.isPresent())
    {
      result.put("status", "failed");
      result.put("message", "User not found.");
      return Result.success();
    }

    // Get appropriate matchmaking manager
    MatchmakingManager manager = getMatchmakingManager(sGameType);
    if (manager == null)
    {
      result.put("status", "failed");
      result.put("message", "Invalid game type specified.");
      return Result.success();
    }

    // Leave the room
    Result<Void> leaveResult = manager.leaveRoom(sRoomId, userOptional.get());
    if (leaveResult.failed())
    {
      result.put("status", "failed");
      result.put("message", leaveResult.getErrorMessage());
      return Result.success();
    }

    // Return success
    result.put("status", "success");
    result.put("message", "Left room successfully.");
    return Result.success();
  }

  private static MatchmakingManager getMatchmakingManager(String gameType)
  {
    switch (gameType.toLowerCase())
    {
      case "chess":
        return ServiceProvider.getInstance().getService(MatchmakingService.class).getChessManager();
      case "connect4":
        return ServiceProvider.getInstance().getService(MatchmakingService.class).getConnect4Manager();
      case "tictactoe":
        return ServiceProvider.getInstance().getService(MatchmakingService.class).getTicTacToeManager();
      default:
        return null;
    }
  }
}
