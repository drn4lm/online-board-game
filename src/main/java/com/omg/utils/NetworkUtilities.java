package com.omg.utils;

import java.util.Map;

public class NetworkUtilities
{
  /**
   * A simple JSON serializer to convert Java objects into JSON format.
   */
  public static String toJson(Object obj)
  {
    // Handle null values.
    if (obj == null)
    {
      return "null";
    }

    // Handle String objects.
    if (obj instanceof String)
    {
      return "\"" + obj + "\"";
    }

    // Handle Numbers and Boolean objects.
    if (obj instanceof Number || obj instanceof Boolean)
    {
      return obj.toString();
    }

    // Handle Map objects (key-value pairs).
    if (obj instanceof Map)
    {
      StringBuilder sb    = new StringBuilder("{");
      boolean       first = true;

      // Iterate through the entries of the Map.
      for (Object entryObj : ((Map<?, ?>) obj).entrySet())
      {
        Map.Entry<?, ?> entry = (Map.Entry<?, ?>) entryObj;
        if (!first)
        {
          sb.append(",");
        }

        // Serialize both key and value.
        sb.append(toJson(entry.getKey()));
        sb.append(":");
        sb.append(toJson(entry.getValue()));
        first = false;
      }

      sb.append("}");
      return sb.toString();
    }

    // Handle Iterable objects (e.g., Lists, Sets).
    if (obj instanceof Iterable)
    {
      StringBuilder sb    = new StringBuilder("[");
      boolean       first = true;

      // Iterate through the elements of the Iterable.
      for (Object item : (Iterable<?>) obj)
      {
        if (!first)
        {
          sb.append(",");
        }
        // Serialize each item in the Iterable.
        sb.append(toJson(item));
        first = false;
      }
      sb.append("]");
      return sb.toString();
    }

    // Handle other types of objects (fallback case)
    return "\"" + obj.toString() + "\"";
  }

  /**
   * Pretty-prints a JSON string.
   *
   * @param sCompactJson The compact JSON string.
   * @return A pretty-printed JSON string.
   */
  public static String prettyPrintJson(String sCompactJson)
  {
    StringBuilder sPrettyJson   = new StringBuilder();
    int           uiIndentLevel = 0;
    boolean       bIsInQuotes   = false;

    for (int i = 0; i < sCompactJson.length(); i++)
    {
      char c = sCompactJson.charAt(i);

      switch (c)
      {
        case '"': // Toggle bIsInQuotes when encountering a double quote.
        {
          sPrettyJson.append(c);
          // Check if it's not an escaped quote.
          if (i == 0 || sCompactJson.charAt(i - 1) != '\\')
          {
            bIsInQuotes = !bIsInQuotes;
          }
        }
        break;

        case '{':
        case '[': // Add indentation and a newline for opening braces/brackets.
        {
          sPrettyJson.append(c);
          if (!bIsInQuotes)
          {
            sPrettyJson.append('\n');
            uiIndentLevel++;
            sPrettyJson.append("  ".repeat(uiIndentLevel));
          }
        }
        break;

        case '}':
        case ']': // Add indentation and a newline for closing braces/brackets.
        {
          if (!bIsInQuotes)
          {
            sPrettyJson.append('\n');
            uiIndentLevel--;
            sPrettyJson.append("  ".repeat(uiIndentLevel));
          }
          sPrettyJson.append(c);
        }
        break;

        case ',': // Add a newline after commas, if not within quotes.
        {
          sPrettyJson.append(c);
          if (!bIsInQuotes)
          {
            sPrettyJson.append('\n');
            sPrettyJson.append("  ".repeat(uiIndentLevel));
          }
        }
        break;

        case ':': // Add a space after colons for readability, if not in quotes.
        {
          sPrettyJson.append(c);
          if (!bIsInQuotes)
          {
            sPrettyJson.append(" ");
          }
        }
        break;

        default: // Append other characters as they are.
        {
          sPrettyJson.append(c);
        }
        break;
      }
    }
    return sPrettyJson.toString();
  }

}
