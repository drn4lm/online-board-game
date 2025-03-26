package com.omg.profile;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.omg.games.GameManager;

/*
 * @version 1.0.0
 */
public class Profile {
    private final Optional<String> m_Name;
    private final String m_sUsername;
    private final String m_sEmail;
    private final RegionEnum m_Region;
    private final Map<String, GameStats> m_GameStatsMap;
    private final Set<String> m_FriendUsernames;
    private final String m_sProfileIcon;

    private Profile(Optional<String> name, String sUsername, String sEmail, RegionEnum region,
            Map<String, GameStats> gameStatsMap, Set<String> friendUsernames, String sProfileIcon)
            throws GameStatsNotRecordedException {
        this.m_Name = name;
        this.m_sUsername = sUsername;
        this.m_sEmail = sEmail;
        this.m_Region = region;
        this.m_GameStatsMap = Collections.unmodifiableMap(gameStatsMap);
        this.m_FriendUsernames = Collections.unmodifiableSet(friendUsernames);
        this.m_sProfileIcon = sProfileIcon;

        for (String gameName : GameManager.getInstance().getGameNames()) {
            if (!m_GameStatsMap.containsKey(gameName)) {
                throw new GameStatsNotRecordedException(gameName);
            }
        }
    }

    public Profile(String sUsername, String sEmail, RegionEnum region,
            Map<String, GameStats> gameStatsMap, Set<String> friendUsernames, String sProfileIcon)
            throws GameStatsNotRecordedException {
        this(Optional.empty(), sUsername, sEmail, region, gameStatsMap, friendUsernames, sProfileIcon);
    }

    public Profile(String sUsername, String sEmail, RegionEnum region,
            Map<String, GameStats> gameStatsMap, Set<String> friendUsernames, String sProfileIcon, String sName)
            throws GameStatsNotRecordedException {
        this(Optional.of(sName), sUsername, sEmail, region, gameStatsMap, friendUsernames, sProfileIcon);
    }

    public Optional<String> getName() {
        return m_Name;
    }

    public String getUsername() {
        return m_sUsername;
    }

    public String getEmail() {
        return m_sEmail;
    }

    public RegionEnum getRegion() {
        return m_Region;
    }

    public String getProfileIcon() {
        return m_sProfileIcon;
    }

    public Set<String> getFriendUsernames() {
        return m_FriendUsernames;
    }

    public GameStats findGameStats(String sGame) throws GameDoesNotExistException, GameStatsNotRecordedException {
        try {
            return m_GameStatsMap.get(sGame);
        } catch (NullPointerException e) {
            if (GameManager.getInstance().doesGameExist(sGame)) {
                throw new GameStatsNotRecordedException(sGame);
            }
            throw new GameDoesNotExistException(sGame);
        }
    }
}
