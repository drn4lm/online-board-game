package com.omg.profile;

public class GameDoesNotExistException extends Exception {
    public GameDoesNotExistException(String sMessage) {
        super("Game of name \"" + sMessage + "\" does not exist");
    }
}
