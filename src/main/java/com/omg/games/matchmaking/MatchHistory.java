package com.omg.games.matchmaking;

import com.omg.profile.User;
import java.time.LocalDateTime;

/**
 * Represents a historical record of a completed match.
 * Stores information about the players, game type, outcome, and when the match occurred.
 *
 * @version 1.0.0
 */
public class MatchHistory {
    private final String m_MatchId;
    private final String m_GameType;
    private final User m_Player1;
    private final User m_Player2;
    private final String m_WinnerUsername;
    private final LocalDateTime m_Timestamp;

    /**
     * Creates a new match history record.
     *
     * @param matchId The unique identifier for this match
     * @param gameType The type of game played (chess, connect4, tictactoe)
     * @param player1 The first player
     * @param player2 The second player
     * @param winnerUsername The username of the winning player, or null for a draw
     */
    public MatchHistory(String matchId, String gameType, User player1, User player2, String winnerUsername) {
        this.m_MatchId = matchId;
        this.m_GameType = gameType;
        this.m_Player1 = player1;
        this.m_Player2 = player2;
        this.m_WinnerUsername = winnerUsername;
        this.m_Timestamp = LocalDateTime.now();
    }

    public String getMatchId() {
        return m_MatchId;
    }

    public String getGameType() {
        return m_GameType;
    }

    public User getPlayer1() {
        return m_Player1;
    }

    public User getPlayer2() {
        return m_Player2;
    }

    public String getWinnerUsername() {
        return m_WinnerUsername;
    }

    public LocalDateTime getTimestamp() {
        return m_Timestamp;
    }

    /**
     * Checks if the given username was a player in this match.
     *
     * @param username The username to check
     * @return true if the username was a player in this match
     */
    public boolean isPlayer(String username) {
        return m_Player1.getUsername().equals(username) || m_Player2.getUsername().equals(username);
    }

    /**
     * Gets the opponent's username for a given player.
     *
     * @param username The username of one player
     * @return The username of the other player, or null if the given username wasn't a player
     */
    public String getOpponentUsername(String username) {
        if (m_Player1.getUsername().equals(username)) {
            return m_Player2.getUsername();
        } else if (m_Player2.getUsername().equals(username)) {
            return m_Player1.getUsername();
        }
        return null;
    }
} 