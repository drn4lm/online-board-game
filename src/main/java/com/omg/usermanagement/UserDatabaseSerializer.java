package com.omg.usermanagement;

import com.omg.log.Log;
import com.omg.profile.User;
import com.omg.types.Result;
import com.omg.utils.JSONParser;
import com.omg.utils.NetworkUtilities;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Integrates periodic serialization using a rotating file approach. Each run
 * creates a new file named with a timestamp and cleans up older files based on
 * a retention policy.
 *
 * @version 1.0.0
 */
public class UserDatabaseSerializer
{
  /**
   * Serializes the entire user database to a file by writing each user as a JSON
   * string on a separate line.
   *
   * @param outFile The file to write the serialized user data.
   * @return A Result indicating success or failure.
   */
  public static Result<Void> serializeUserDatabase(File outFile)
  {
    Result<Collection<User>> usersResult = UserDatabase.getInstance().getAllUsers();
    if (usersResult.failed())
    {
      return Result.failure("Could not retrieve the user database for serialization.");
    }

    Collection<User> users = usersResult.getValue().get();

    try (BufferedWriter writer = new BufferedWriter(new FileWriter(outFile)))
    {
      for (User user : users)
      {
        Result<Map<String, Object>> mapResult = ProfileService.packUserMap(user);
        if (mapResult.failed() || mapResult.getValue().isEmpty())
        {
          Log.error("Failed to pack user map " + user.getUsername() + ": " + mapResult.getErrorMessage());
          continue;
        }
        Map<String, Object> userMap = mapResult.getValue().get();

        String sJsonLine = NetworkUtilities.toJson(userMap);

        writer.write(sJsonLine);
        writer.newLine();
      }
      // Ensure all data is flushed to disk.
      writer.flush();
    } catch (IOException e)
    {
      return Result.failure("Error writing to file: " + e.getMessage());
    }
    return Result.success();
  }

  /**
   * Deserializes the user database by reading each line of the file.
   *
   * @param inFile The file containing one JSON user per line.
   * @return A Result indicating success or failure.
   */
  public static Result<Void> deserializeUserDatabase(File inFile)
  {
    if (inFile == null || !inFile.exists())
    {
      return Result.failure("File does not exist: " + inFile);
    }
    try (BufferedReader reader = new BufferedReader(new FileReader(inFile)))
    {
      String sLine;
      while ((sLine = reader.readLine()) != null)
      {
        // Skip empty lines.
        if (sLine.trim().isEmpty())
        {
          continue;
        }
        try
        {
          Object parsed = new JSONParser(sLine).parse();
          if (parsed instanceof Map)
          {
            @SuppressWarnings("unchecked")
            Map<String, Object> userMap = (Map<String, Object>) parsed;

            Result<User> userResult = ProfileService.parseUserMap(userMap, false);
            if (userResult.failed())
            {
              Log.error("Failed to parse user from map: " + userResult.getErrorMessage());
              continue;
            }

            User         user       = userResult.getValue().get();
            Result<Void> saveResult = UserDatabase.getInstance().saveUser(user);
            if (saveResult.failed())
            {
              Log.error("Failed to save user " + user.getUsername() + ": " + saveResult.getErrorMessage());
            }
          } else
          {
            Log.error("Invalid JSON format; expected object but got: " + parsed.getClass().getSimpleName());
          }
        } catch (Exception e)
        {
          Log.error("Error processing line: " + e.getMessage());
        }
      }
    } catch (IOException e)
    {
      return Result.failure("Error reading file: " + e.getMessage());
    }
    return Result.success();
  }

  // Scheduler to run the periodic background task.
  private static ScheduledExecutorService s_Scheduler = Executors.newSingleThreadScheduledExecutor();

  /**
   * Returns a new output file based on a rotating file naming convention.
   *
   * @param baseDir The base directory for storing files.
   * @param sPrefix The filename prefix.
   * @param sSuffix The filename suffix.
   * @return A new File instance with the generated name.
   */
  private static File getRotatingOutputFile(File baseDir, String sPrefix, String sSuffix)
  {
    // Format the current date and time (e.g., "20250408_175325").
    SimpleDateFormat sdf        = new SimpleDateFormat("yyyyMMdd_HHmmss");
    String           sTimestamp = sdf.format(new Date());
    String           sFileName  = sPrefix + "_" + sTimestamp + sSuffix;
    return new File(baseDir, sFileName);
  }

  /**
   * Deletes files in the given directory that match the specified naming pattern
   * and are older than the provided retention time.
   *
   * @param baseDir           The directory to scan.
   * @param sPrefix           The file prefix to match.
   * @param sSuffix           The file suffix to match.
   * @param uiRetentionMillis Files older than this period (in milliseconds) will
   *                          be deleted.
   */
  private static void cleanupOldFiles(File baseDir, String sPrefix, String sSuffix, long uiRetentionMillis)
  {
    if (!baseDir.exists() || !baseDir.isDirectory())
    {
      return;
    }

    File[] files = baseDir.listFiles((dir, sName) -> sName.startsWith(sPrefix) && sName.endsWith(sSuffix));
    if (files == null)
    {
      return;
    }

    long uiTimeNow = System.currentTimeMillis();
    for (File file : files)
    {
      if (uiTimeNow - file.lastModified() > uiRetentionMillis)
      {
        boolean bIsDeleted = file.delete();
        if (!bIsDeleted)
        {
          Log.error("Failed to delete old file: " + file.getAbsolutePath());
        } else
        {
          Log.info("Deleted stale file: " + file.getAbsolutePath());
        }
      }
    }
  }

  /**
   * Starts an indefinite periodic task which serializes the current state of the
   * user database into a rotated file. After a successful serialization, the
   * scheduler cleans up any files older than the retention period.
   *
   * @param baseDir           The directory where serialized files will be saved.
   * @param sFilePrefix       The prefix used for file names.
   * @param sFileSuffix       The suffix used for file names (e.g., ".json").
   * @param uiRetentionMillis Retention period (in milliseconds) after which files
   *                          are deleted.
   * @param uiInitialDelay    Delay before the first serialization.
   * @param uiPeriod          Interval between serializations.
   * @param unit              Time unit for uiInitialDelay and period.
   */
  public static void startPeriodicSerializationRotating(File baseDir, String sFilePrefix, String sFileSuffix, long uiRetentionMillis, long uiInitialDelay, long uiPeriod, TimeUnit unit)
  {
    Runnable serializerTask = new Runnable()
    {
      @Override
      public void run()
      {
        // Generate a new file name based on the rotation policy.
        File         outFile = getRotatingOutputFile(baseDir, sFilePrefix, sFileSuffix);
        Result<Void> result  = serializeUserDatabase(outFile);
        if (result.failed())
        {
          Log.error("Periodic serialization failed: " + result.getErrorMessage());
        } else
        {
          Log.info("User database serialized successfully at " + new Date() + " to " + outFile.getAbsolutePath());
          // Clean up old files as per the configured retention policy.
          cleanupOldFiles(baseDir, sFilePrefix, sFileSuffix, uiRetentionMillis);
        }
      }
    };

    if (s_Scheduler.isShutdown() || s_Scheduler.isTerminated())
    {
      // Recreate the scheduler if terminated.
      s_Scheduler = Executors.newSingleThreadScheduledExecutor();
    }
    // Schedule the task to run at fixed intervals.
    s_Scheduler.scheduleAtFixedRate(serializerTask, uiInitialDelay, uiPeriod, unit);
  }

  /**
   * Shuts down the periodic serialization scheduler.
   */
  public static void stopPeriodicSerialization()
  {
    s_Scheduler.shutdown();
    try
    {
      if (!s_Scheduler.awaitTermination(60, TimeUnit.SECONDS))
      {
        s_Scheduler.shutdownNow();
      }
    } catch (InterruptedException e)
    {
      s_Scheduler.shutdownNow();
      Thread.currentThread().interrupt();
    }
  }
}
