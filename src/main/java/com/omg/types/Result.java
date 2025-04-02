package com.omg.types;

import java.util.Optional;

/**
 * Represents a result with a specific status and associated optional payload or
 * error message. The result can indicate either success or failure, with a
 * payload or error message accordingly.
 *
 * @param <T> The type of the payload value contained in the Result.
 * @version 1.0.0
 */
public final class Result<T>
{
  private final ResultEnum  m_Result;
  private final Optional<T> m_Value;
  private final String      m_sErrorMessage;
  private boolean success;

  /**
   * Constructs a Result object with the given status, payload, and error message.
   *
   * @param result        The ResultEnum indicating the status (SUCCESS or
   *                      FAILURE).
   * @param value         The payload associated with a successful result. Can be
   *                      null for void results.
   * @param sErrorMessage The error message associated with a failed result. Must
   *                      be non-null.
   * @throws IllegalArgumentException if the parameters are inconsistent with the
   *                                  result status.
   */
  private Result(ResultEnum result, T value, String sErrorMessage, boolean bPermitVoid)
  {
    m_Result = result;
    m_Value  = Optional.ofNullable(value);

    if (m_Result == ResultEnum.FAILURE)
    {
      if (sErrorMessage == null)
      {
        throw new IllegalArgumentException("The error message cannot be null for a failed result.");
      }
      m_sErrorMessage = sErrorMessage;
    } else
    {
      if (value == null && !bPermitVoid)
      {
        throw new IllegalArgumentException("The payload cannot be null for a successful result, except for void results.");
      }
      m_sErrorMessage = "";
    }
  }

  /**
   * Checks whether the result indicates success.
   *
   * @return true if the result is successful; false otherwise.
   */
  public boolean succeeded()
  {
    return m_Result == ResultEnum.SUCCESS;
  }

  /**
   * Checks whether the result indicates failure.
   *
   * @return true if the result indicates failure; false otherwise.
   */
  public boolean failed()
  {
    return m_Result == ResultEnum.FAILURE;
  }

  /**
   * Retrieves the optional payload of a successful result.
   *
   * @return An Optional containing the payload, or empty if there is none.
   * @throws IllegalStateException if the result is a failure.
   */
  public Optional<T> getValue()
  {
    if (failed())
    {
      throw new IllegalStateException("Cannot retrieve the payload from a failed result.");
    }
    return m_Value;
  }

  /**
   * Retrieves the error message from a failed result.
   *
   * @return The error message as a string.
   * @throws IllegalStateException if the result is a success.
   */
  public String getErrorMessage()
  {
    if (succeeded())
    {
      throw new IllegalStateException("Cannot retrieve the error message from a successful result.");
    }
    return m_sErrorMessage;
  }

  /**
   * Asserts that the result is successful, throwing a ResultException otherwise.
   *
   * @param sMessage The exception message if the assertion fails.
   * @throws ResultException if the result is a failure.
   */
  public void assertSuccess(String sMessage) throws ResultException
  {
    if (!succeeded())
    {
      throw new ResultException(sMessage);
    }
  }

  /**
   * Ignores the result without any action or consequence.
   */
  public void ignoreResult()
  {
  }

  /**
   * Compares this Result instance with another object for equality.
   *
   * @param rhs The object to compare to.
   * @return true if the objects are equal; false otherwise.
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
   * Computes the hash code for this Result instance.
   *
   * @return The computed hash code.
   */
  @Override
  public int hashCode()
  {
    int uiResult = m_Result != null ? m_Result.hashCode() : 0;
    uiResult = 31 * uiResult + (m_Value != null ? m_Value.hashCode() : 0); // Uses 31 * uiResult to ensure good hash distribution.
    return uiResult;
  }

  /**
   * Creates a successful Result instance with no payload.
   *
   * @return A Result<Void> object indicating success.
   */
  public static Result<Void> success()
  {
    return new Result<>(ResultEnum.SUCCESS, null, "", true);
  }

  /**
   * Creates a successful Result instance with a specified payload.
   *
   * @param <T>   The type parameter for the Result payload.
   * @param value The payload value to associate with the success result.
   * @return A Result object indicating success with the given payload.
   */
  public static <T> Result<T> success(T value)
  {
    return new Result<>(ResultEnum.SUCCESS, value, "", false);
  }

  /**
   * Creates a failed Result instance with a specified error message.
   *
   * @param <T>           The type parameter for the Result payload.
   * @param sErrorMessage The error message to associate with the failed result.
   * @return A Result object indicating failure with the given error message.
   */
  public static <T> Result<T> failure(String sErrorMessage)
  {
    return new Result<>(ResultEnum.FAILURE, null, sErrorMessage, true);
  }

  /**
   * Converts a boolean value into a Result object.
   *
   * @param <T>     The type of the payload contained in the Result.
   * @param bResult The boolean value indicating success (true) or failure
   *                (false).
   * @return A Result object. If bResult is true, it returns a successful Result
   *         with no payload (void). If bResult is false, it returns a failed
   *         Result with a default error message.
   */
  public static Result<Void> toResult(boolean bResult)
  {
    if (bResult)
    {
      return Result.success();
    } else
    {
      return Result.failure("Operation failed due to unknown reasons.");
    }
  }

  public boolean isSuccess() {
    return success;
  }

  public void setSuccess(boolean success) {
    this.success = success;
  }

  /**
   * Represents exceptions thrown by Result methods when an error occurs.
   */
  public static final class ResultException extends Exception
  {
    /**
     * Constructs a ResultException with the given error message.
     *
     * @param sMessage The message describing the exception.
     */
    public ResultException(String sMessage)
    {
      super(sMessage);
    }
  }
}
