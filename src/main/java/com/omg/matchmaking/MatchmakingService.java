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
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class MatchmakingService {
    private final Map<GameType, List<User>> queues;
    private final Map<String, User> userStates;
    private final Object queueLock = new Object();

    public enum GameType {
        TIC_TAC_TOE,
        CHESS,
        CONNECT_FOUR
    }

    public MatchmakingService() {
        this.queues = new ConcurrentHashMap<>();
        this.userStates = new ConcurrentHashMap<>();
        
        // Initialize queues for each game type
        for (GameType type : GameType.values()) {
            queues.put(type, new CopyOnWriteArrayList<>());
        }
    }

    /**
     * Adds a user to the matchmaking queue for a specific game type.
     *
     * @param user the user to add to the queue
     * @param gameType the type of game to queue for
     * @return a successful Result if the user is added, or a failure Result with
     *         a reason message
     */
    public Result<Void> addToQueue(User user, GameType gameType) {
        if (user == null) {
            return Result.failure("User cannot be null");
        }

        synchronized (queueLock) {
            if (userStates.containsKey(user.getUsername())) {
                return Result.failure("User is already in a queue or in a game");
            }

            List<User> queue = queues.get(gameType);
            if (queue == null) {
                return Result.failure("Invalid game type");
            }

            queue.add(user);
            userStates.put(user.getUsername(), user);
            return Result.success(null);
        }
    }

    /**
     * Removes a user from the matchmaking queue.
     *
     * @param user the user to remove from the queue
     * @return a successful Result if the user is removed, or a failure Result with
     *         a reason message
     */
    public Result<Void> removeFromQueue(User user) {
        if (user == null) {
            return Result.failure("User cannot be null");
        }

        synchronized (queueLock) {
            if (!userStates.containsKey(user.getUsername())) {
                return Result.failure("User is not in any queue");
            }

            // Remove from all queues
            for (List<User> queue : queues.values()) {
                queue.remove(user);
            }
            userStates.remove(user.getUsername());
            return Result.success(null);
        }
    }

    /**
     * Returns the number of users currently in the matchmaking queue for a specific game type.
     *
     * @param gameType the type of game to check
     * @return the number of users in the queue
     */
    public int getQueueSize(GameType gameType) {
        List<User> queue = queues.get(gameType);
        return queue != null ? queue.size() : 0;
    }

    /**
     * Returns a snapshot of the current queue for a specific game type.
     *
     * @param gameType the type of game to get the queue for
     * @return a list of users in the queue
     */
    public List<User> getQueue(GameType gameType) {
        List<User> queue = queues.get(gameType);
        return queue != null ? new ArrayList<>(queue) : new ArrayList<>();
    }

    /**
     * Cancels matchmaking and removes all users from all queues.
     *
     * @return a successful Result if all users are removed
     */
    public Result<Void> cancelMatchmakingForAll() {
        synchronized (queueLock) {
            for (List<User> queue : queues.values()) {
                queue.clear();
            }
            userStates.clear();
            return Result.success(null);
        }
    }

    /**
     * Checks if a user is in any queue.
     *
     * @param user the user to check
     * @return true if the user is in a queue, false otherwise
     */
    public boolean isUserInQueue(User user) {
        return user != null && userStates.containsKey(user.getUsername());
    }

    /**
     * Gets the game type a user is queued for.
     *
     * @param user the user to check
     * @return the game type the user is queued for, or null if not in any queue
     */
    public GameType getUserQueueType(User user) {
        if (user == null || !userStates.containsKey(user.getUsername())) {
            return null;
        }

        for (Map.Entry<GameType, List<User>> entry : queues.entrySet()) {
            if (entry.getValue().contains(user)) {
                return entry.getKey();
            }
        }
        return null;
    }
} 