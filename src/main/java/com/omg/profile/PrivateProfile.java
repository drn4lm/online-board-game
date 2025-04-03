package com.omg.profile;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.omg.types.Result;

/**
 * Like the profile class but contains sensitive/private information about the
 * profile too (nothing related to the passwords though). Instance should only
 * be retrieved by a verified user signed into this profile.
 * 
 * @version 1.0.0
 */
public class PrivateProfile
{
  private final PublicProfile m_PublicProfile;
  private final String        m_sEmail;

  protected PrivateProfile(PublicProfile publicProfile, String sEmail)
  {
    m_PublicProfile = publicProfile;
    m_sEmail        = sEmail;
  }

  static protected Result<PrivateProfile> newProfile(Optional<String> name, String sUsername, String sEmail, RegionEnum region, Map<String, PublicGameStats> gameStatsMap, Set<String> friendUsernames, String sProfileIcon, Instant joinTime)
  {
    var publicProfileResult = PublicProfile.newProfile(name, sUsername, region, gameStatsMap, friendUsernames, sProfileIcon, joinTime);
    if (publicProfileResult.failed())
    {
      return Result.failure(publicProfileResult.getErrorMessage());
    }
    return Result.success(new PrivateProfile(publicProfileResult.getValue().get(), sEmail));
  }

  public String getEmail()
  {
    return m_sEmail;
  }

  public PublicProfile getPublicProfile()
  {
    return m_PublicProfile;
  }

  /**
   * Queries the server for a PrivateProfile.
   * 
   * @param sUsername Username of the profile to retrieve
   * @return A PrivateProfile from the server
   */
  public static Result<PrivateProfile> retrieve(String sUsername)
  {
    throw new UnsupportedOperationException("Not implemented");
  }

  /**
   * Queries the server for a PrivateProfile.
   * 
   * @param publicProfile
   * @return A PrivateProfile from the server
   */
  public static Result<PrivateProfile> retrieve(PublicProfile publicProfile)
  {
    return PrivateProfile.retrieve(publicProfile.getUsername());
  }
}
