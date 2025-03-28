package com.omg.types;

import java.util.Optional;

/**
 * Final class representing a Result with a ResultEnum value and an optional
 * payload.
 *
 * @version 1.0.0
 * @param <T> The type of the payload value contained in the Result.
 */
public final class Result<T>
{
  private final ResultEnum  m_Result;
  private final Optional<T> m_Value;

  /**
   * Constructs a Result with the specified ResultEnum value and optional payload.
   *
   * @param result The ResultEnum value indicating success or failure.
   * @param value  The payload associated with the result, may be null.
   */
  public Result(ResultEnum result, T value)
  {
    m_Result = result;
    m_Value  = Optional.ofNullable(value);
  }

  /**
   * Constructs a Result with only a ResultEnum value (no payload).
   *
   * @param result The ResultEnum value indicating success or failure.
   */
  public Result(ResultEnum result)
  {
    this(result, null);
  }

  /**
   * Constructs a Result from a boolean variable and optional payload.
   *
   * @param bResult The boolean value indicating success or failure.
   * @param value   The payload associated with the result, may be null.
   */
  public Result(boolean bResult, T value)
  {
    this(bResult ? ResultEnum.SUCCESS : ResultEnum.FAILURE, value);
  }

  /*
   * Constructs a Result with only a boolean value (no payload).
   *
   * @param bResult The boolan value indicating success or failure.
   */
  public Result(boolean bResult)
  {
    this(bResult ? ResultEnum.SUCCESS : ResultEnum.FAILURE, null);
  }

  /**
   * Checks if the result is a success.
   *
   * @return true if the result is SUCCESS, false otherwise.
   */
  public boolean succeeded()
  {
    return m_Result == ResultEnum.SUCCESS;
  }

  /**
   * Checks if the result is a failure.
   *
   * @return true if the result is FAILURE, false otherwise.
   */
  public boolean failed()
  {
    return m_Result == ResultEnum.FAILURE;
  }

  /**
   * Retrieves the optional payload associated with the result.
   *
   * @return An {@link Optional} containing the payload value, or empty if no
   *         value exists.
   */
  public Optional<T> getValue()
  {
    return m_Value;
  }

  /**
   * Asserts that the function succeeded. In case of failure, throws a
   * ResultException.
   *
   * @param message The message for the exception if the assertion fails.
   * @throws ResultException if the result is not SUCCESS.
   */
  public void assertSuccess(String message) throws ResultException
  {
    if (!succeeded())
    {
      throw new ResultException(message);
    }
  }

  /**
   * Ignores the result and does nothing.
   */
  public void ignoreResult()
  {
  }

  /**
   * Compares this Result with another object for equality.
   *
   * @param rhs The object to compare with.
   * @return true if the objects are equal, false otherwise.
   */
  @Override
  public boolean equals(Object rhs)
  {
    if (this == rhs)
    {
      return true;
    }
    if (rhs == null || getClass() != rhs.getClass())
    {
      return false;
    }
    Result<?> result = (Result<?>) rhs;
    return m_Result == result.m_Result && m_Value.equals(result.m_Value);
  }

  /**
   * Computes the hash code for this Result.
   *
   * @return The hash code value.
   */
  @Override
  public int hashCode()
  {
    int uiResult = m_Result != null ? m_Result.hashCode() : 0;
    uiResult = 31 * uiResult + (m_Value != null ? m_Value.hashCode() : 0); // Uses 31 * uiResult to ensure good hash distribution.
    return uiResult;
  }

  /**
   * Exception class for Result-related errors.
   */
  public static final class ResultException extends Exception
  {
    /**
     * Constructs a ResultException with the specified message.
     *
     * @param sMessage The message for the exception.
     */
    public ResultException(String sMessage)
    {
      super(sMessage);
    }
  }
}
