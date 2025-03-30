package com.omg.profile;

/**
 * Publicly available game stats associated with a profile.
 * 
 * @version 1.0.0
 */
public class PublicGameStats
{
  private final int    m_iGamesPlayed;
  private final int    m_iWins;
  private final int    m_iLosses;
  private final int    m_iDraws;
  private final double m_dWinRate;
  private final double m_dAverageMovesPerGame;
  private final int    m_iBestWinStreak;

  protected PublicGameStats(int iGamesPlayed, int iWins, int iLosses, int iDraws, double dWinRate, double dAverageMovesPerGame, int iBestWinStreak)
  {
    this.m_iGamesPlayed         = iGamesPlayed;
    this.m_iWins                = iWins;
    this.m_iLosses              = iLosses;
    this.m_iDraws               = iDraws;
    this.m_dWinRate             = dWinRate;
    this.m_dAverageMovesPerGame = dAverageMovesPerGame;
    this.m_iBestWinStreak       = iBestWinStreak;
  }

  public double getWinRate()
  {
    return m_dWinRate;
  }

  public double getAverageMovesPerGame()
  {
    return m_dAverageMovesPerGame;
  }

  public int getBestWinStreak()
  {
    return m_iBestWinStreak;
  }

  public int getGamesPlayed()
  {
    return m_iGamesPlayed;
  }

  public int getWins()
  {
    return m_iWins;
  }

  public int getLosses()
  {
    return m_iLosses;
  }

  public int getDraws()
  {
    return m_iDraws;
  }
}
