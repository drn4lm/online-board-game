package com.omg.utils;

import java.util.*;

/**
 * A complete JSON parser implemented in Java.
 *
 * This recursive descent parser handles: - Objects: { "key" : value, ... } -
 * Arrays: [ value, value, ... ] - Strings (with escape sequences) - Numbers
 * (integers, decimals, exponents) - Booleans: true, false - Null literal: null
 *
 * @version 1.0.0
 */
public class JSONParser
{
  private String m_sInput;
  private int    m_iPosition;
  private int    m_uiLength;

  public JSONParser(String sInput)
  {
    m_sInput    = sInput;
    m_iPosition = 0;
    m_uiLength  = sInput.length();
  }

  /**
   * Parses the entire JSON input.
   *
   * @return Parsed JSON as a Java object. JSON objects become Map<String,
   *         Object>, arrays become List<Object>, and primitives become their
   *         equivalent types.
   */
  public Object parse()
  {
    skipWhiteSpace();

    Object result = parseValue();

    skipWhiteSpace();

    if (m_iPosition != m_uiLength)
    {
      throw new RuntimeException("Extra characters after the end of JSON input");
    }
    return result;
  }

  /**
   * Recursively parses a JSON value.
   */
  private Object parseValue()
  {
    skipWhiteSpace();

    if (m_iPosition >= m_uiLength)
    {
      throw new RuntimeException("Unexpected end of input");
    }

    char ch = m_sInput.charAt(m_iPosition);
    if (ch == '{')
    {
      return parseObject();
    } else if (ch == '[')
    {
      return parseArray();
    } else if (ch == '"')
    {
      return parseString();
    } else if (ch == 't')
    {
      return parseTrue();
    } else if (ch == 'f')
    {
      return parseFalse();
    } else if (ch == 'n')
    {
      return parseNull();
    } else if (ch == '-' || isDigit(ch))
    {
      return parseNumber();
    }
    throw new RuntimeException("Unexpected character: " + ch);
  }

  /**
   * Parses a JSON object.
   */
  private Map<String, Object> parseObject()
  {
    Map<String, Object> obj = new HashMap<>();

    expectChar('{');
    skipWhiteSpace();

    // Check for empty object
    if (peekChar() == '}')
    {
      m_iPosition++; // consume '}'
      return obj;
    }

    while (true)
    {
      skipWhiteSpace();

      String sKey = parseString(); // Parse the key (always a string)

      skipWhiteSpace();
      expectChar(':'); // Expect a colon after the key
      skipWhiteSpace();

      Object value = parseValue(); // Parse the associated value
      obj.put(sKey, value);

      skipWhiteSpace();

      char ch = nextChar();
      if (ch == '}')
      {
        break;
      } else if (ch != ',')
      {
        throw new RuntimeException("Expected a comma in object at position " + m_iPosition);
      }
    }
    return obj;
  }

  /**
   * Parses a JSON array.
   */
  private List<Object> parseArray()
  {
    List<Object> arr = new ArrayList<>();

    expectChar('[');
    skipWhiteSpace();

    // Check for empty array
    if (peekChar() == ']')
    {
      m_iPosition++; // consume ']'
      return arr;
    }

    while (true)
    {
      skipWhiteSpace();

      Object value = parseValue();
      arr.add(value);

      skipWhiteSpace();

      char ch = nextChar();
      if (ch == ']')
      {
        break;
      } else if (ch != ',')
      {
        throw new RuntimeException("Expected a comma in array at position " + m_iPosition);
      }
    }
    return arr;
  }

  /**
   * Parses a JSON string.
   */
  private String parseString()
  {
    expectChar('"');

    StringBuilder sb = new StringBuilder();

    while (m_iPosition < m_uiLength)
    {
      char ch = nextChar();
      if (ch == '"')
      {
        return sb.toString();
      } else if (ch == '\\')
      {
        if (m_iPosition >= m_uiLength)
        {
          throw new RuntimeException("Unexpected end of string escape sequence");
        }
        char esc = nextChar();
        switch (esc)
        {
          case '"':
            sb.append('"');
          break;
          case '\\':
            sb.append('\\');
          break;
          case '/':
            sb.append('/');
          break;
          case 'b':
            sb.append('\b');
          break;
          case 'f':
            sb.append('\f');
          break;
          case 'n':
            sb.append('\n');
          break;
          case 'r':
            sb.append('\r');
          break;
          case 't':
            sb.append('\t');
          break;
          case 'u': // Unicode sequence.
            if (m_iPosition + 4 > m_uiLength)
            {
              throw new RuntimeException("Invalid Unicode escape sequence");
            }
            String sHex = m_sInput.substring(m_iPosition, m_iPosition + 4);
            try
            {
              int code = Integer.parseInt(sHex, 16);
              sb.append((char) code);
            } catch (NumberFormatException e)
            {
              throw new RuntimeException("Invalid Unicode escape sequence: " + sHex);
            }
            m_iPosition += 4;
          break;
          default:
            throw new RuntimeException("Invalid escape character: \\" + esc);
        }
      } else
      {
        sb.append(ch);
      }
    }
    throw new RuntimeException("Unterminated string literal");
  }

  /**
   * Parses a JSON number.
   */
  private Object parseNumber()
  {
    int start = m_iPosition;

    // Optional minus sign
    if (peekChar() == '-')
    {
      m_iPosition++;
    }

    if (peekChar() == '0')
    {
      m_iPosition++;
    } else if (isDigit(peekChar()))
    {
      while (m_iPosition < m_uiLength && isDigit(peekChar()))
      {
        m_iPosition++;
      }
    } else
    {
      throw new RuntimeException("Invalid number format at position " + m_iPosition);
    }

    // Fractional part
    if (m_iPosition < m_uiLength && peekChar() == '.')
    {
      m_iPosition++; // consume the dot
      if (!isDigit(peekChar()))
      {
        throw new RuntimeException("Digit expected after decimal point at position " + m_iPosition);
      }
      while (m_iPosition < m_uiLength && isDigit(peekChar()))
      {
        m_iPosition++;
      }
    }

    // Exponent part
    if (m_iPosition < m_uiLength && (peekChar() == 'e' || peekChar() == 'E'))
    {
      m_iPosition++; // consume 'e' or 'E'
      if (peekChar() == '+' || peekChar() == '-')
      {
        m_iPosition++;
      }
      if (!isDigit(peekChar()))
      {
        throw new RuntimeException("Digit expected in exponent at position " + m_iPosition);
      }
      while (m_iPosition < m_uiLength && isDigit(peekChar()))
      {
        m_iPosition++;
      }
    }

    String sNumber = m_sInput.substring(start, m_iPosition);
    try
    {
      if (sNumber.contains(".") || sNumber.contains("e") || sNumber.contains("E"))
      {
        return Double.parseDouble(sNumber);
      } else
      {
        // If the number fits into an integer range, return Integer; otherwise, Long.
        long value = Long.parseLong(sNumber);
        if (value <= Integer.MAX_VALUE && value >= Integer.MIN_VALUE)
        {
          return (int) value;
        }
        return value;
      }
    } catch (NumberFormatException e)
    {
      throw new RuntimeException("Invalid number: " + sNumber, e);
    }
  }

  /**
   * Parses the JSON literal "true".
   */
  private Object parseTrue()
  {
    if (m_iPosition + 3 >= m_uiLength || !m_sInput.startsWith("true", m_iPosition))
    {
      throw new RuntimeException("Expected literal 'true' at position " + m_iPosition);
    }
    m_iPosition += 4;
    return Boolean.TRUE;
  }

  /**
   * Parses the JSON literal "false".
   */
  private Object parseFalse()
  {
    if (m_iPosition + 4 >= m_uiLength || !m_sInput.startsWith("false", m_iPosition))
    {
      throw new RuntimeException("Expected literal 'false' at position " + m_iPosition);
    }
    m_iPosition += 5;
    return Boolean.FALSE;
  }

  /**
   * Parses the JSON literal "null".
   */
  private Object parseNull()
  {
    if (m_iPosition + 3 >= m_uiLength || !m_sInput.startsWith("null", m_iPosition))
    {
      throw new RuntimeException("Expected literal 'null' at position " + m_iPosition);
    }
    m_iPosition += 4;
    return null;
  }

  /**
   * Skips whitespace characters.
   */
  private void skipWhiteSpace()
  {
    while (m_iPosition < m_uiLength)
    {
      char ch = m_sInput.charAt(m_iPosition);
      if (ch == ' ' || ch == '\n' || ch == '\r' || ch == '\t')
      {
        m_iPosition++;
      } else
      {
        break;
      }
    }
  }

  /**
   * Returns the next character and advances the position.
   */
  private char nextChar()
  {
    if (m_iPosition >= m_uiLength)
    {
      throw new RuntimeException("Unexpected end of input");
    }
    return m_sInput.charAt(m_iPosition++);
  }

  /**
   * Peeks at the next character without consuming it.
   */
  private char peekChar()
  {
    if (m_iPosition >= m_uiLength)
    {
      return '\0';
    }
    return m_sInput.charAt(m_iPosition);
  }

  /**
   * Expects the next non-whitespace character to be the specified character.
   */
  private void expectChar(char expected)
  {
    skipWhiteSpace();

    if (m_iPosition >= m_uiLength || m_sInput.charAt(m_iPosition) != expected)
    {
      throw new RuntimeException("Expected '" + expected + "' at position " + m_iPosition);
    }
    m_iPosition++;
  }

  /**
   * Checks if the character is between '0' and '9'.
   */
  private boolean isDigit(char ch)
  {
    return ch >= '0' && ch <= '9';
  }
}
