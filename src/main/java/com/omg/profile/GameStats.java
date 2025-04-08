package com.omg.profile;

/**
 * Publicly available game stats associated with a profile.
 * 
 * @version 1.0.0
 */
public class GameStats
{
  // Hard stats for TicTacToe
  private int m_iTicTacToeGamesPlayed;
  private int m_iTicTacToeWins;
  private int m_iTicTacToeLosses;
  private int m_iTicTacToeDraws;
  private int m_iTicTacToeBestWinStreak;

  // Hard stats for Chess
  private int m_iChessGamesPlayed;
  private int m_iChessWins;
  private int m_iChessLosses;
  private int m_iChessDraws;
  private int m_iChessBestWinStreak;

  // Hard stats for Connect4
  private int m_iConnect4GamesPlayed;
  private int m_iConnect4Wins;
  private int m_iConnect4Losses;
  private int m_iConnect4Draws;
  private int m_iConnect4BestWinStreak;

  /**
   * This GameStats constructor initializes all the stats to zero since when a
   * user is first made they don't have any stats.
   */
  public GameStats()
  {
    // All fields are initialized to 0 by default.
  }

  /**
   * The updateTicTacToeStats method updates the game stats for the TicTacToe
   * game.
   * 
   * @param iGamesPlayed   The new number of TicTacToe games played.
   * @param iWins          The new number of TicTacToe wins.
   * @param iLosses        The new number of TicTacToe losses.
   * @param iDraws         The new number of TicTacToe draws.
   * @param iBestWinStreak The new best win streak for TicTacToe.
   */
  public void setTicTacToeStats(int iGamesPlayed, int iWins, int iLosses, int iDraws, int iBestWinStreak)
  {
    m_iTicTacToeGamesPlayed   = iGamesPlayed;
    m_iTicTacToeWins          = iWins;
    m_iTicTacToeLosses        = iLosses;
    m_iTicTacToeDraws         = iDraws;
    m_iTicTacToeBestWinStreak = iBestWinStreak;
  }

  /**
   * The updateChessStats method updates the game stats for the Chess game.
   * 
   * @param iGamesPlayed   The new number of Chess games played.
   * @param iWins          The new number of Chess wins.
   * @param iLosses        The new number of Chess losses.
   * @param iDraws         The new number of Chess draws.
   * @param iBestWinStreak The new best win streak for Chess.
   */
  public void setChessStats(int iGamesPlayed, int iWins, int iLosses, int iDraws, int iBestWinStreak)
  {
    m_iChessGamesPlayed   = iGamesPlayed;
    m_iChessWins          = iWins;
    m_iChessLosses        = iLosses;
    m_iChessDraws         = iDraws;
    m_iChessBestWinStreak = iBestWinStreak;
  }

  /**
   * The updateConnect4Stats method updates the game stats for the Connect4 game.
   * 
   * @param iGamesPlayed   The new number of Connect4 games played.
   * @param iWins          The new number of Connect4 wins.
   * @param iLosses        The new number of Connect4 losses.
   * @param iDraws         The new number of Connect4 draws.
   * @param iBestWinStreak The new best win streak for Connect4.
   */
  public void setConnect4Stats(int iGamesPlayed, int iWins, int iLosses, int iDraws, int iBestWinStreak)
  {
    m_iConnect4GamesPlayed   = iGamesPlayed;
    m_iConnect4Wins          = iWins;
    m_iConnect4Losses        = iLosses;
    m_iConnect4Draws         = iDraws;
    m_iConnect4BestWinStreak = iBestWinStreak;
  }

  /**
   * Calculates the TicTacToe win rate.
   * 
   * @return the TicTacToe win rate as a double.
   */
  public double calculateTicTacToeWinRate()
  {
    return m_iTicTacToeGamesPlayed > 0 ? (double) m_iTicTacToeWins / m_iTicTacToeGamesPlayed : 0;
  }

  /**
   * Calculates the Chess win rate.
   * 
   * @return the Chess win rate as a double.
   */
  public double calculateChessWinRate()
  {
    return m_iChessGamesPlayed > 0 ? (double) m_iChessWins / m_iChessGamesPlayed : 0;
  }

  /**
   * Calculates the Connect4 win rate.
   * 
   * @return the Connect4 win rate as a double.
   */
  public double calculateConnect4WinRate()
  {
    return m_iConnect4GamesPlayed > 0 ? (double) m_iConnect4Wins / m_iConnect4GamesPlayed : 0;
  }

  /**
   * Calculates the overall games played by summing up games played across all
   * game types.
   * 
   * @return the overall games played.
   */
  public int calculateOverallGamesPlayed()
  {
    return m_iTicTacToeGamesPlayed + m_iChessGamesPlayed + m_iConnect4GamesPlayed;
  }

  /**
   * Calculates the overall wins by summing up wins across all game types.
   * 
   * @return the overall wins.
   */
  public int calculateOverallWins()
  {
    return m_iTicTacToeWins + m_iChessWins + m_iConnect4Wins;
  }

  /**
   * Calculates the overall losses by summing up losses across all game types.
   * 
   * @return the overall losses.
   */
  public int calculateOverallLosses()
  {
    return m_iTicTacToeLosses + m_iChessLosses + m_iConnect4Losses;
  }

  /**
   * Calculates the overall draws by summing up draws across all game types.
   * 
   * @return the overall draws.
   */
  public int calculateOverallDraws()
  {
    return m_iTicTacToeDraws + m_iChessDraws + m_iConnect4Draws;
  }

  /**
   * Calculates the overall win rate as the ratio of overall wins to overall games
   * played.
   * 
   * @return the overall win rate.
   */
  public double calculateOverallWinRate()
  {
    int totalGames = calculateOverallGamesPlayed();
    return totalGames > 0 ? (double) calculateOverallWins() / totalGames : 0;
  }

  /**
   * Calculates the overall best win streak by taking the maximum best win streak
   * among all game types.
   * 
   * @return the overall best win streak.
   */
  public int calculateOverallBestWinStreak()
  {
    return Math.max(Math.max(m_iTicTacToeBestWinStreak, m_iChessBestWinStreak), m_iConnect4BestWinStreak);
  }

  /**
   * This method gets the TicTacToe games played stats.
   * 
   * @return an int of the overall TicTacToe games played.
   */
  public int getTicTacToeGamesPlayed()
  {
    return m_iTicTacToeGamesPlayed;
  }

  /**
   * This method gets the TicTacToe wins stats.
   * 
   * @return an int of the overall TicTacToe wins.
   */
  public int getTicTacToeWins()
  {
    return m_iTicTacToeWins;
  }

  /**
   * This method gets the TicTacToe losses stats.
   * 
   * @return an int of the overall TicTacToe losses.
   */
  public int getTicTacToeLosses()
  {
    return m_iTicTacToeLosses;
  }

  /**
   * This method gets the TicTacToe draws stats.
   * 
   * @return an int of the overall TicTacToe draws.
   */
  public int getTicTacToeDraws()
  {
    return m_iTicTacToeDraws;
  }

  /**
   * This method gets the TicTacToe best win streak stat.
   * 
   * @return an int of the overall TicTacToe best win streak.
   */
  public int getTicTacToeBestWinStreak()
  {
    return m_iTicTacToeBestWinStreak;
  }

  /**
   * This method gets the Chess games played stats.
   * 
   * @return an int of the overall Chess games played.
   */
  public int getChessGamesPlayed()
  {
    return m_iChessGamesPlayed;
  }

  /**
   * This method gets the Chess wins stats.
   * 
   * @return an int of the overall Chess wins.
   */
  public int getChessWins()
  {
    return m_iChessWins;
  }

  /**
   * This method gets the Chess losses stats.
   * 
   * @return an int of the overall Chess losses.
   */
  public int getChessLosses()
  {
    return m_iChessLosses;
  }

  /**
   * This method gets the Chess draws stats.
   * 
   * @return an int of the overall Chess draws.
   */
  public int getChessDraws()
  {
    return m_iChessDraws;
  }

  /**
   * This method gets the Chess best win streak stat.
   * 
   * @return an int of the overall Chess best win streak.
   */
  public int getChessBestWinStreak()
  {
    return m_iChessBestWinStreak;
  }

  /**
   * This method gets the Connect4 games played.
   * 
   * @return an int of the overall Connect4 games played.
   */
  public int getConnect4GamesPlayed()
  {
    return m_iConnect4GamesPlayed;
  }

  /**
   * This method gets the Connect4 wins stats.
   * 
   * @return an int of the overall Connect4 wins.
   */
  public int getConnect4Wins()
  {
    return m_iConnect4Wins;
  }

  /**
   * This method gets the Connect4 losses stats.
   * 
   * @return an int of the overall Connect4 losses.
   */
  public int getConnect4Losses()
  {
    return m_iConnect4Losses;
  }

  /**
   * This method gets the Connect4 draws stats.
   * 
   * @return an int of the overall Connect4 draws.
   */
  public int getConnect4Draws()
  {
    return m_iConnect4Draws;
  }

  /**
   * This method gets the Connect4 best win streak stat.
   * 
   * @return an int of the overall Connect4 best win streak.
   */
  public int getConnect4BestWinStreak()
  {
    return m_iConnect4BestWinStreak;
  }
}
