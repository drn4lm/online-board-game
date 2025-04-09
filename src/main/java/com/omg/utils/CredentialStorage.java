package com.omg.utils;

import java.io.*;
import java.util.Properties;

/**
 * Utility class for storing and retrieving user credentials locally.
 * Only passwords are encrypted for security.
 */
public class CredentialStorage {
    private static final String CREDENTIALS_FILE = "user_credentials.properties";
    private static final String USERNAME_KEY = "username";
    private static final String PASSWORD_KEY = "password";

    /**
     * Saves user credentials to a local file (password is encrypted)
     * @param username The username to save
     * @param password The password to save
     */
    public static void saveCredentials(String username, String password) {
        try {
          // Initialize password encryption
            String encryptedPassword = PasswordUtilities.encryptPassword(password);

            // Stores username normally, stores password in encrypted form
            if (encryptedPassword != null) {
                Properties props = new Properties();
                props.setProperty(USERNAME_KEY, username);
                props.setProperty(PASSWORD_KEY, encryptedPassword);

                // Save to local file
                try (OutputStream output = new FileOutputStream(CREDENTIALS_FILE)) {
                    props.store(output, "User credentials (encrypted password)");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Retrieves saved credentials from the local file
     * @return A String array containing [username, password] or null if no credentials exist
     */
    public static String[] getSavedCredentials() {
        Properties props = new Properties();
        try (InputStream input = new FileInputStream(CREDENTIALS_FILE)) {
            props.load(input);

            // Retrieves user credentials from locally stored file
            String username = props.getProperty(USERNAME_KEY);
            String encryptedPassword = props.getProperty(PASSWORD_KEY);
            
            if (username != null && encryptedPassword != null) {
              // Decrypts password
                String password = PasswordUtilities.decryptPassword(encryptedPassword);
                
                if (password != null) {
                    return new String[]{username, password};
                }
            }
        } catch (IOException e) {
        }
        return null;
    }

    /**
     * Clears any saved credentials if "Remember Me" is unchecked
     */
    public static void clearCredentials() {
        File file = new File(CREDENTIALS_FILE);
        if (file.exists()) {
            file.delete();
        }
    }
}
