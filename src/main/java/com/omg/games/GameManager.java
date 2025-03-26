package com.omg.games;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/*
 * @version 1.0.0
 */
public class GameManager {
    private static final GameManager m_Instance = new GameManager();
    private final Set<String> m_GameNamesSet;
    private final List<String> m_GameNamesList;

    private GameManager() {
        m_GameNamesList = List.of("chess", "tictactoe", "connectfour");
        var gameNamesSet = new HashSet<String>();
        gameNamesSet.addAll(m_GameNamesList);
        m_GameNamesSet = Collections.unmodifiableSet(gameNamesSet);
    }

    public static synchronized GameManager getInstance() {
        return m_Instance;
    }

    public boolean doesGameExist(String sGame) {
        return m_GameNamesSet.contains(sGame);
    }

    public List<String> getGameNames() {
        return m_GameNamesList;
    }
}
