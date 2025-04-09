package com.omg.usermanagement;

import static org.junit.jupiter.api.Assertions.*;

import com.omg.profile.Region;
import com.omg.profile.User;
import com.omg.types.Result;
import org.junit.jupiter.api.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class UserDatabaseSerializerTest
{
  private File m_TemporaryDirectory;

  @BeforeEach
  public void setUp() throws Exception
  {
    // Create a temporary directory for test files.
    m_TemporaryDirectory = Files.createTempDirectory("UserDbSerializerTest").toFile();

    // Clear the user database completely.
    clearUserDatabase();
  }

  @AfterEach
  public void tearDown() throws Exception
  {
    // Stop periodic serialization if running.
    UserDatabaseSerializer.stopPeriodicSerialization();

    // Clean up files in temp directory and remove the directory itself.
    if (m_TemporaryDirectory != null && m_TemporaryDirectory.exists())
    {
      File[] files = m_TemporaryDirectory.listFiles();
      if (files != null)
      {
        for (File file : files)
        {
          file.delete();
        }
      }
      m_TemporaryDirectory.delete();
    }

    // Clear the user database once again.
    clearUserDatabase();
  }

  /**
   * Uses reflection to clear the static m_UserMap (and reset the singleton
   * instance) in UserDatabase.
   */
  private void clearUserDatabase() throws Exception
  {
    Field userMapField = UserDatabase.class.getDeclaredField("m_UserMap");
    userMapField.setAccessible(true);
    @SuppressWarnings("unchecked")
    java.util.concurrent.ConcurrentHashMap<String, User> userMap = (java.util.concurrent.ConcurrentHashMap<String, User>) userMapField.get(null);
    userMap.clear();

    Field instanceField = UserDatabase.class.getDeclaredField("m_Instance");
    instanceField.setAccessible(true);
    instanceField.set(null, null);
  }

  @Test
  public void testSerializeUserDatabase() throws Exception
  {
    User         testUser   = new User("testUser", "testPass", "testSalt", "test@example.com", Optional.of(""), Region.NORTH_AMERICA);
    Result<Void> saveResult = UserDatabase.getInstance().saveUser(testUser);
    assertTrue(saveResult.succeeded(), "Failed to save test user.");

    // Create a temporary file to serialize the database.
    File         outFile             = new File(m_TemporaryDirectory, "serializationTest.json");
    Result<Void> serializationResult = UserDatabaseSerializer.serializeUserDatabase(outFile);
    assertTrue(serializationResult.succeeded(), "Serialization failed: " + (serializationResult.succeeded() ? "" : serializationResult.getErrorMessage()));
    assertTrue(outFile.exists(), "Output file does not exist.");
    assertTrue(outFile.length() > 0, "Output file is empty.");

    // Check that the output contains the serialized test user.
    try (BufferedReader reader = new BufferedReader(new FileReader(outFile)))
    {
      String  sLine;
      boolean bWasUserFound = false;
      while ((sLine = reader.readLine()) != null)
      {
        if (sLine.contains("testUser"))
        {
          bWasUserFound = true;
          break;
        }
      }
      assertTrue(bWasUserFound, "Serialized output does not contain test user.");
    }
  }

  @Test
  public void testDeserializeUserDatabase() throws Exception
  {
    // Prepare a temporary file with a valid JSON line for a user.
    File inFile = new File(m_TemporaryDirectory, "deserializationTest.json");
    try (FileWriter writer = new FileWriter(inFile))
    {
      // Construct a JSON string matching the expected structure.
      String sJsonLine = "{\"password\":\"nhxdMiNBJ9KXsZvfYidfhiCYKJbQKyw7jlWLkXfQMhM=\",\"profileicon\":\"assets\\/images\\/profile_picture_wolf.png\",\"salt\":\"RVqeyiVWf4eZdWCyNmPC5Q==\",\"jointime\":1744177894399,\"securityanswers\":[\"te\",\"te\",\"te\"],\"name\":null,\"securityquestions\":[\"What is your mother's maiden name?\",\"What was the name of your first pet?\",\"What country did you live in as a child?\"],\"gamestats\":{\"c4Draws\":0,\"chessDraws\":0,\"chessBestWinStreak\":0,\"tttGamesPlayed\":0,\"tttBestWinStreak\":0,\"c4BestWinStreak\":0,\"chessLosses\":0,\"c4GamesPlayed\":0,\"chessGamesPlayed\":0,\"chessWins\":0,\"c4Losses\":0,\"tttLosses\":0,\"tttWins\":0,\"tttDraws\":0,\"c4Wins\":0},\"email\":\"theoe\",\"status\":\"succeeded\",\"username\":\"theoe\",\"friendusernames\":[]}";
      writer.write(sJsonLine);
      writer.write(System.lineSeparator());
    }

    // Ensure the database is clear before deserialization.
    clearUserDatabase();

    Result<Void> deserializationResult = UserDatabaseSerializer.deserializeUserDatabase(inFile);
    assertTrue(deserializationResult.succeeded(), "Deserialization failed: " + (deserializationResult.succeeded() ? "" : deserializationResult.getErrorMessage()));

    // Verify that the deserialized user exists.
    Result<User> findResult = UserDatabase.getInstance().findByUsername("theoe");
    assertTrue(findResult.succeeded(), "User 'theoe' not found after deserialization.");
  }

  @Test
  public void testPeriodicSerializationRotating() throws Exception
  {
    User         testUser   = new User("periodicUser", "pass", "salt", "periodic@example.com", Optional.of(""), Region.NORTH_AMERICA);
    Result<Void> saveResult = UserDatabase.getInstance().saveUser(testUser);
    assertTrue(saveResult.succeeded(), "Failed to save periodic test user.");

    // Start periodic serialization with:
    // - Files stored in m_TemporaryDirectory
    // - Filename prefix "testUserDB" and suffix ".json"
    // - Retention period of 1500 milliseconds (1.5 s)
    // - Serialization interval of 1 second.
    long uiRetentionMillis = 1500;
    long uiInitialDelay    = 0;
    long uiPeriod          = 1;   // seconds

    UserDatabaseSerializer.startPeriodicSerializationRotating(m_TemporaryDirectory, "testUserDB", ".json", uiRetentionMillis, uiInitialDelay, uiPeriod, TimeUnit.SECONDS);

    // Let the scheduler run for a few cycles.
    Thread.sleep(4000); // Sleep 4 seconds to allow several serialization cycles.

    // Stop the periodic serialization.
    UserDatabaseSerializer.stopPeriodicSerialization();

    // List the rotating files in m_TemporaryDirectory.
    File[] files = m_TemporaryDirectory.listFiles((dir, sName) -> sName.startsWith("testUserDB") && sName.endsWith(".json"));
    assertNotNull(files, "No rotation files found in m_TemporaryDirectory.");
    assertTrue(files.length > 0, "No serialization files generated.");

    long uiTimeNow = System.currentTimeMillis();
    // Verify that no file is stale. We allow a buffer to cover scheduling delays.
    for (File file : files)
    {
      long uiAge = uiTimeNow - file.lastModified();
      assertTrue(uiAge <= uiRetentionMillis + 2000, "Found an old file (" + file.getName() + ") that should have been deleted.");
    }
  }
}
