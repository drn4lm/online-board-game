package com.omg.matchmaking;

import com.omg.network.GameClient;
import com.omg.network.HandlerComponent;
import com.omg.network.MessageHandler;
import com.omg.network.TransmitMode;
import com.omg.profile.User;
import com.omg.types.Result;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

private List<User> getCurrentQueueSnapshot() {
  return new ArrayList<>(queue); // a method that returns the queue.
}

public List<User> getQueue() {
  return List.copyOf(queue); // added a getter for the queue
}



public class MatchmakingService {
    private List<User> queue;
    private Map<String, User> userStates;

    public MatchmakingService() {
        this.queue = new ArrayList<>();
        this.userStates = new HashMap<>();
    }

    /**
     * Adds a user to the matchmaking queue.
     *
     * @param user the user to add to the queue
     * @return a successful Result if the user is added, or a failure Result with
     *         a reason message
     */
    public Result<Void> addToQueue(User user) {
        if (userStates.containsKey(user.getUsername())) {
            return Result.failure("User is already in the queue or in a game.");
        }
        queue.add(user);
        userStates.put(user.getUsername(), user);
        return Result.success(null);
    }

    /**
     * Removes a user from the matchmaking queue.
     *
     * @param user the user to remove from the queue
     * @return a successful Result if the user is removed, or a failure Result with
     *         a reason message
     */
    public Result<Void> removeFromQueue(User user) {
        if (!userStates.containsKey(user.getUsername())) {
            return Result.failure("User is not in the queue.");
        }
        queue.remove(user);
        userStates.remove(user.getUsername());
        return Result.success(null);
    }

  /**
   * Returns the number of users currently in the matchmaking queue.
   *
   * @return the number of users in the queue
   */
  public int getQueueSize() {
    return queue.size();
  }

  /**
   * Cancels matchmaking and removes all users from the queue.
   *
   * @return a successful Result if all users are removed
   */
  private void clearAllQueues() {
    queue.clear();
    userStates.clear();
  }

  public Result<Void> cancelMatchmakingForAll() {
    clearAllQueues();
    return Result.success(null);
  }






} 