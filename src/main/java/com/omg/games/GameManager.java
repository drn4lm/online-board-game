package com.omg.games;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Generic utility functions and state based functions for game-related code.
 * It's a singleton used by calling `getInstance` to retrieve an instance of the
 * class.
 * 
 * @version 1.0.0
 */
public class GameManager
{
  private static final GameManager s_Instance = new GameManager();
  private final Set<String>        m_GameNamesSet;
  private final List<String>       m_GameNamesList;

  private GameManager()
  {
    m_GameNamesList = List.of("chess", "tictactoe", "connectfour");
    m_GameNamesSet  = Set.copyOf(m_GameNamesList);
  }

  public static GameManager getInstance()
  {
    return s_Instance;
  }

  /**
   * Checks if the string input is "chess", "tictactoe", or "connectfour"
   */
  public boolean doesGameExist(String sGame)
  {
    return m_GameNamesSet.contains(sGame);
  }

  public List<String> getGameNames()
  {
    return m_GameNamesList;
  }
}
