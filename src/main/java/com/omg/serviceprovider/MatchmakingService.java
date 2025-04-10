package com.omg.serviceprovider;

import com.omg.games.matchmaking.MatchmakingManager;

/**
 * A service that manages multiple MatchmakingManager instances for different game types.
 * This service follows the singleton pattern and provides access to three different
 * matchmaking managers for chess, connect4, and tic-tac-toe games.
 *
 * @version 1.0.0
 */
public class MatchmakingService {
    private static MatchmakingService m_Instance;
    
    // Three MatchmakingManager instances for different game types
    private final MatchmakingManager m_ChessManager;        // For chess games
    private final MatchmakingManager m_Connect4Manager;     // For connect4 games
    private final MatchmakingManager m_TicTacToeManager;   // For tic-tac-toe games

    private MatchmakingService() {
        // Initialize the three MatchmakingManager instances for different game types
        m_ChessManager = new MatchmakingManager(50);
        m_Connect4Manager = new MatchmakingManager(50);
        m_TicTacToeManager = new MatchmakingManager(50);
    }

    /**
     * Returns the singleton instance of the MatchmakingService.
     *
     * @return The singleton instance of MatchmakingService.
     */
    public static synchronized MatchmakingService getInstance() {
        if (m_Instance == null) {
            m_Instance = new MatchmakingService();
        }
        return m_Instance;
    }

    /**
     * Gets the MatchmakingManager for chess games.
     *
     * @return The MatchmakingManager for chess games.
     */
    public MatchmakingManager getChessManager() {
        return m_ChessManager;
    }

    /**
     * Gets the MatchmakingManager for connect4 games.
     *
     * @return The MatchmakingManager for connect4 games.
     */
    public MatchmakingManager getConnect4Manager() {
        return m_Connect4Manager;
    }

    /**
     * Gets the MatchmakingManager for tic-tac-toe games.
     *
     * @return The MatchmakingManager for tic-tac-toe games.
     */
    public MatchmakingManager getTicTacToeManager() {
        return m_TicTacToeManager;
    }
} 