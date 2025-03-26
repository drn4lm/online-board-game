package com.omg.profile;

public class GameStatsNotRecordedException extends Exception {
    public GameStatsNotRecordedException(String sMessage) {
        super("Game \"" + sMessage + "\" does not have stats recorded");
    }
}
