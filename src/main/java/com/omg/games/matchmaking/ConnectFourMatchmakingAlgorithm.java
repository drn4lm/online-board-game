package com.omg.games.matchmaking;

import com.omg.log.Log;
import com.omg.profile.User;
import com.omg.types.Result;
import com.omg.types.Types;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

public class ConnectFourMatchmakingAlgorithm implements IRoomAssignmentAlgorithm
{
  // Connect4 requires exactly 2 players per room.
  private final int m_uiPlayersNeeded = 2;

  @Override
  public void processQueue(ConcurrentLinkedQueue<User> matchmakingQueue, MatchmakingManager matchmakingManager, int iDefaultCapacity)
  {
    while (matchmakingQueue.size() >= m_uiPlayersNeeded)
    {
      List<User> listUsers = new ArrayList<>();
      for (int i = 0; i < m_uiPlayersNeeded; ++i)
      {
        User user = matchmakingQueue.poll();
        if (user != null)
        {
          listUsers.add(user);
        }
      }

      // Create a room with a name that identifies it as a Connect4 room.
      Result<Room> roomResult = matchmakingManager.createRoom("Connect4Room-" + System.currentTimeMillis(), m_uiPlayersNeeded);
      if (roomResult.succeeded())
      {
        Room room = roomResult.getValue().get();
        for (User user : listUsers)
        {
          Types.ignoreUnused(room.addUser(user)); // You might check the result if needed.
        }
        Log.info("Created Connect4 room: " + room.getRoomId());
      } else
      {
        Log.error("Failed to create Connect4 room: " + roomResult.getErrorMessage());
      }
    }
  }
}
