package com.omg.types;

/**
 * Final class representing a Result with a ResultEnum value.
 *
 * @version 1.0.0
 */
public final class Result
{
  private ResultEnum m_Result;

  /**
   * Constructs a Result with the specified ResultEnum value.
   *
   * @param result The ResultEnum value for this Result.
   */
  public Result(ResultEnum result)
  {
    m_Result = result;
  }

  /**
   * Constructs a Result from a boolean variable.
   *
   * @param bResult The boolean value for this Result.
   */
  public Result(boolean bResult)
  {
    m_Result = bResult ? ResultEnum.SUCCESS : ResultEnum.FAILURE;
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
   * Ignores the result.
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
      return true;

    if (rhs == null || getClass() != rhs.getClass())
      return false;

    Result result = (Result) rhs;

    return m_Result == result.m_Result;
  }

  /**
   * Computes the hash code for this Result.
   *
   * @return The hash code value.
   */
  @Override
  public int hashCode()
  {
    return m_Result != null ? m_Result.hashCode() : 0;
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
