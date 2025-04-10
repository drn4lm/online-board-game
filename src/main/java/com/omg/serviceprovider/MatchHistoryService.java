package com.omg.serviceprovider;

import com.omg.games.matchmaking.MatchHistory;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * A service that manages the storage and retrieval of match history.
 * This service follows the singleton pattern and provides methods to
 * record match outcomes and query match history.
 *
 * @version 1.0.0
 */
public class MatchHistoryService {
    private static MatchHistoryService m_Instance;
    
    // Store match history by match ID
    private final Map<String, MatchHistory> m_MatchHistory;
    // Store match IDs by username for quick lookup
    private final Map<String, List<String>> m_UserMatchHistory;

    private MatchHistoryService() {
        m_MatchHistory = new ConcurrentHashMap<>();
        m_UserMatchHistory = new ConcurrentHashMap<>();
    }

    /**
     * Returns the singleton instance of the MatchHistoryService.
     *
     * @return The singleton instance of MatchHistoryService.
     */
    public static synchronized MatchHistoryService getInstance() {
        if (m_Instance == null) {
            m_Instance = new MatchHistoryService();
        }
        return m_Instance;
    }

    /**
     * Records a completed match in the history.
     *
     * @param matchHistory The match history to record
     */
    public void recordMatch(MatchHistory matchHistory) {
        m_MatchHistory.put(matchHistory.getMatchId(), matchHistory);
        
        // Update user match history indices
        String player1Username = matchHistory.getPlayer1().getUsername();
        String player2Username = matchHistory.getPlayer2().getUsername();
        
        m_UserMatchHistory.computeIfAbsent(player1Username, k -> new ArrayList<>())
                         .add(matchHistory.getMatchId());
        m_UserMatchHistory.computeIfAbsent(player2Username, k -> new ArrayList<>())
                         .add(matchHistory.getMatchId());
    }

    /**
     * Gets the match history for a specific user.
     *
     * @param username The username to get match history for
     * @return A list of match history entries where the user participated
     */
    public List<MatchHistory> getUserMatchHistory(String username) {
        List<String> matchIds = m_UserMatchHistory.get(username);
        if (matchIds == null) {
            return new ArrayList<>();
        }
        
        return matchIds.stream()
                      .map(m_MatchHistory::get)
                      .collect(Collectors.toList());
    }

    /**
     * Gets the match history between two specific users.
     *
     * @param username1 The first username
     * @param username2 The second username
     * @return A list of match history entries where both users participated
     */
    public List<MatchHistory> getMatchHistoryBetweenUsers(String username1, String username2) {
        List<MatchHistory> user1History = getUserMatchHistory(username1);
        return user1History.stream()
                          .filter(match -> match.isPlayer(username2))
                          .collect(Collectors.toList());
    }

    /**
     * Gets the match history for a specific game type.
     *
     * @param gameType The game type to filter by
     * @return A list of match history entries for the specified game type
     */
    public List<MatchHistory> getGameTypeMatchHistory(String gameType) {
        return m_MatchHistory.values().stream()
                           .filter(match -> match.getGameType().equalsIgnoreCase(gameType))
                           .collect(Collectors.toList());
    }

    /**
     * Gets a specific match history by its ID.
     *
     * @param matchId The match ID to look up
     * @return The match history entry, or null if not found
     */
    public MatchHistory getMatchById(String matchId) {
        return m_MatchHistory.get(matchId);
    }
} 