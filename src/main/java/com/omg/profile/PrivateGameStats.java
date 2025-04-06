package com.omg.profile;

/**
 * Contains private game statistic information of a profile, such as the current
 * win streak. Instance should only be retrieved by an authenticated user signed
 * into the profile.
 * 
 * @version 1.0.0
 */
public class PrivateGameStats
{
  private final PublicGameStats m_PublicGameStats;
  private final int             m_iCurrentWinStreak;

  protected PrivateGameStats(PublicGameStats publicGameStats, int iCurrentWinStreak)
  {
    m_PublicGameStats   = publicGameStats;
    m_iCurrentWinStreak = iCurrentWinStreak;
  }

  protected PrivateGameStats(int iGamesPlayed, int iWins, int iLosses, int iDraws, double dWinRate, double dAverageMovesPerGame, int iBestWinStreak, int iCurrentWinStreak)
  {
    m_PublicGameStats   = new PublicGameStats(iGamesPlayed, iWins, iLosses, iDraws, dWinRate, dAverageMovesPerGame, iBestWinStreak);
    m_iCurrentWinStreak = iCurrentWinStreak;
  }

  public PublicGameStats getPublicGameStats()
  {
    return m_PublicGameStats;
  }

  /**
   * Gets the current win streak associated with these game stats.
   * 
   * @return Win streak. A streak of wins is cumulatively positive. A streak of
   *         losses is cumulatively negative.
   */
  public int getCurrentWinStreak()
  {
    return m_iCurrentWinStreak;
  }
}
