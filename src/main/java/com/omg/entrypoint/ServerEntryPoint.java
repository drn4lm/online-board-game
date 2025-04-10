package com.omg.entrypoint;

import java.io.File;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import com.omg.log.Log;
import com.omg.network.GameServer;
import com.omg.types.Result;
import com.omg.usermanagement.UserDatabaseSerializer;

import javafx.application.Platform;

public class ServerEntryPoint
{
  public static void serverMain(String[] args)
  {
    // Validate command-line arguments.
    if (args == null || args.length < 2)
    {
      Log.error("Insufficient arguments. Usage: <program> <arg0> <port>");
      return;
    }

    // Get the working directory.
    File workingDirectory = Path.of("").toAbsolutePath().toFile();
    Log.info("Working directory: " + workingDirectory.getAbsolutePath());

    // Create a subdirectory for backups.
    File backupDirectory = new File(workingDirectory, "backups");
    if (!backupDirectory.exists())
    {
      if (backupDirectory.mkdirs())
      {
        Log.info("Created backup directory: " + backupDirectory.getAbsolutePath());
      } else
      {
        Log.error("Failed to create backup directory.");
      }
    }

    // Begin User Database Deserialization.
    File lastUserDbFile = findMostRecentSerializationFile(backupDirectory, "userdatabase", ".json");
    if (lastUserDbFile != null)
    {
      Log.info("Loading user database from: " + lastUserDbFile.getAbsolutePath());

      Result<Void> deserializationResult = UserDatabaseSerializer.deserializeUserDatabase(lastUserDbFile);
      if (deserializationResult.failed())
      {
        Log.error("User database deserialization error: " + deserializationResult.getErrorMessage());
      } else
      {
        Log.info("User database successfully loaded from file.");
      }
    } else
    {
      Log.info("No previous user database file found. Starting with an empty database.");
    }

    // Begin User Database Serialization.
    long uiRetentionMillis = 1800000; // 30 minutes
    long uiInitialDelay    = 0;
    long uiPeriod          = 60;      // Seconds

    UserDatabaseSerializer.startPeriodicSerializationRotating(backupDirectory, "userdatabase", ".json", uiRetentionMillis, uiInitialDelay, uiPeriod, TimeUnit.SECONDS);

    GameServer gameServer = new GameServer(Integer.parseInt(args[1]));

    Platform.startup(() -> {});

    gameServer.registerAnnotatedHandlersRaw("com.omg");

    // Since start() never returns under normal operation, we only see a result if
    // an error occurs.
    Result<Void> result = gameServer.start();
    if (result.failed())
    {
      Log.error("Server terminated with failure.");
    }
  }

  /**
   * Searches the specified directory for files that match the given naming
   * pattern, and returns the most recently modified file.
   *
   * @param directory The directory to search.
   * @param sPrefix   The file prefix to match.
   * @param sSuffix   The file suffix to match.
   * @return The most recent file, or null if none is found.
   */
  private static File findMostRecentSerializationFile(File directory, String sPrefix, String sSuffix)
  {
    File[] files = directory.listFiles((dir, sName) -> sName.startsWith(sPrefix) && sName.endsWith(sSuffix));
    if (files == null || files.length == 0)
    {
      return null;
    }
    File mostRecent = files[0];
    for (File file : files)
    {
      if (file.lastModified() > mostRecent.lastModified())
      {
        mostRecent = file;
      }
    }
    return mostRecent;
  }
}
