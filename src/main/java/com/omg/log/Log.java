package com.omg.log;

/**
 * A global logging utility class with different log levels. This class follows
 * the Singleton pattern to ensure only one instance of the logger.
 *
 * @version 1.0.0
 */
public class Log
{
  /**
   * Enum for log levels.
   */
  public enum LogLevel
  {
    INFO, WARN, ERROR
  }

  private static Log instance = null;

  /**
   * Private constructor to prevent instantiation.
   */
  private Log()
  {
  }

  /**
   * Returns the singleton instance of the Log class.
   *
   * @return the singleton instance of the Log class.
   */
  public static synchronized Log getInstance()
  {
    if (instance == null)
    {
      instance = new Log();
    }
    return instance;
  }

  /**
   * Logs a message with the specified log level.
   *
   * @param level    the log level.
   * @param sMessage the message to log.
   */
  private void log(LogLevel level, String sMessage)
  {
    String sLogMessage = String.format("[%s] %s", level, sMessage);

    switch (level)
    {
      case INFO:
      case WARN:
      {
        System.out.println(sLogMessage);
      }
      break;
      case ERROR:
      {
        System.err.println(sLogMessage);
      }
      break;
      default:
      break;
    }
  }

  /**
   * Logs an info level message.
   *
   * @param message the message to log.
   */
  public static void info(String message)
  {
    Log.getInstance().log(LogLevel.INFO, message);
  }

  /**
   * Logs a warning level message.
   *
   * @param message the message to log.
   */
  public static void warn(String message)
  {
    Log.getInstance().log(LogLevel.WARN, message);
  }

  /**
   * Logs an error level message.
   *
   * @param message the message to log.
   */
  public static void error(String message)
  {
    Log.getInstance().log(LogLevel.ERROR, message);
  }
}
