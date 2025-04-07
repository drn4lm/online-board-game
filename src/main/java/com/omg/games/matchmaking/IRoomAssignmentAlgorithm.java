package com.omg.games.matchmaking;

import java.util.concurrent.ConcurrentLinkedQueue;

import com.omg.profile.User;

/**
 * Interface for an algorithm that assigns users from a matchmaking queue into
 * rooms.
 *
 * @version 1.0.0
 */
public interface IRoomAssignmentAlgorithm
{
  /**
   * Processes the matchmaking queue and creates room assignments.
   *
   * @param matchmakingQueue   The queue of waiting users.
   * @param matchmakingManager The MatchmakingManager instance that can create
   *                           rooms.
   * @param uiDefaultCapacity  The default capacity for rooms.
   */
  void processQueue(ConcurrentLinkedQueue<User> matchmakingQueue, MatchmakingManager matchmakingManager, int uiDefaultCapacity);
}