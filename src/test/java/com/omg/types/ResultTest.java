package com.omg.types;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

public class ResultTest
{
  /**
   * Tests that a non‑void successful result created with a valid payload behaves
   * as expected.
   */
  @Test
  public void testSuccessWithPayload()
  {
    // Create a successful result with a non-null String payload.
    Result<String> result = Result.success("payload");

    // Verify that the result indicates success.
    assertTrue(result.succeeded(), "Result should indicate success.");
    assertFalse(result.failed(), "Result should not indicate failure.");

    // Verify that getValue returns an Optional wrapping the payload.
    Optional<String> optValue = result.getValue();
    assertTrue(optValue.isPresent(), "Expected the value to be present.");
    assertEquals("payload", optValue.get(), "Payload should match the provided value.");

    // Ensure that calling getErrorMessage on a successful result throws an
    // exception.
    IllegalStateException exception = assertThrows(IllegalStateException.class, result::getErrorMessage);
    assertEquals("Cannot retrieve the error message from a successful result.", exception.getMessage());
  }

  /**
   * Tests that attempting to create a successful result for a non-void type with
   * a null payload throws an IllegalArgumentException.
   */
  @Test
  public void testSuccessWithNullPayloadThrows()
  {
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
    {
      Result.<String>success(null);
    });
    assertEquals("The payload cannot be null for a successful result, except for void results.", exception.getMessage());
  }

  /**
   * Tests that calling the no‑argument success() method (for a void result) is
   * permitted.
   */
  @Test
  public void testVoidSuccess()
  {
    // Calling no-argument success() permits void results.
    Result<Void> result = Result.success();
    assertTrue(result.succeeded(), "Void success result should indicate success.");
    assertFalse(result.failed(), "Void success result should not indicate failure.");

    // For a void success, the Optional will be empty.
    Optional<Void> optValue = result.getValue();
    assertFalse(optValue.isPresent(), "Void success should return an empty Optional as payload.");

    // Attempting to retrieve the error message should throw an exception.
    IllegalStateException exception = assertThrows(IllegalStateException.class, result::getErrorMessage);
    assertEquals("Cannot retrieve the error message from a successful result.", exception.getMessage());
  }

  /**
   * Tests that a failed result behaves as expected.
   */
  @Test
  public void testFailureResult()
  {
    // Create a failed result with an error message.
    Result<String> result = Result.failure("error occurred");
    assertFalse(result.succeeded(), "Failure result should not indicate success.");
    assertTrue(result.failed(), "Failure result should indicate failure.");

    // Ensure the error message is accessible.
    assertEquals("error occurred", result.getErrorMessage(), "Error message should match provided string.");

    // Retrieving the payload from a failure result should throw an exception.
    IllegalStateException exception = assertThrows(IllegalStateException.class, result::getValue);
    assertEquals("Cannot retrieve the payload from a failed result.", exception.getMessage());
  }

  /**
   * Tests that constructing a failure result with a null error message throws an
   * exception.
   */
  @Test
  public void testFailureWithNullErrorMessageThrows()
  {
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
    {
      Result.<String>failure(null);
    });
    assertEquals("The error message cannot be null for a failed result.", exception.getMessage());
  }

  /**
   * Tests the toResult(boolean) method. When the boolean is false, it should
   * return a failure result with the default error message. When true, it yields
   * a successful (void) result.
   */
  @Test
  public void testToResult()
  {
    // bResult == false yields a failure.
    Result<Void> failureResult = Result.toResult(false);
    assertFalse(failureResult.succeeded(), "toResult(false) should yield a failure result.");
    assertTrue(failureResult.failed(), "toResult(false) should indicate failure.");
    assertEquals("Operation failed due to unknown reasons.", failureResult.getErrorMessage());
    IllegalStateException exceptionForValue = assertThrows(IllegalStateException.class, failureResult::getValue);
    assertEquals("Cannot retrieve the payload from a failed result.", exceptionForValue.getMessage());

    // bResult == true yields a void successful result.
    Result<Void> successResult = Result.toResult(true);
    assertTrue(successResult.succeeded(), "toResult(true) should yield a successful result.");
    assertFalse(successResult.failed(), "toResult(true) should not indicate failure.");
    Optional<Void> optValue = successResult.getValue();
    assertFalse(optValue.isPresent(), "Void success result should have an empty Optional.");
    IllegalStateException exceptionForErrorMsg = assertThrows(IllegalStateException.class, successResult::getErrorMessage);
    assertEquals("Cannot retrieve the error message from a successful result.", exceptionForErrorMsg.getMessage());
  }

  /**
   * Tests that assertSuccess behaves correctly: It completes silently on a
   * success and throws a ResultException on failure.
   */
  @Test
  public void testAssertSuccess() throws Exception
  {
    // A successful result should pass the assertSuccess check.
    Result<String> successResult = Result.success("ok");
    assertDoesNotThrow(() -> successResult.assertSuccess("This should not trigger an exception."));

    // A failure result should trigger a ResultException.
    Result<String>         failureResult = Result.failure("operation failed");
    Result.ResultException exception     = assertThrows(Result.ResultException.class, () ->
                                         {
                                           failureResult.assertSuccess("Failure detected");
                                         });
    assertEquals("Failure detected", exception.getMessage());
  }

  /**
   * Tests that ignoreResult() does not throw exceptions regardless of the result
   * type.
   */
  @Test
  public void testIgnoreResult()
  {
    // For a failure result.
    Result<String> failureResult = Result.failure("dummy error");
    assertDoesNotThrow(() -> failureResult.ignoreResult());

    // For a successful result.
    Result<String> successResult = Result.success("dummy payload");
    assertDoesNotThrow(() -> successResult.ignoreResult());
  }

  /**
   * Tests the equals and hashCode methods for successful results.
   */
  @Test
  public void testEqualsAndHashCodeForSuccessResults()
  {
    Result<String> result1         = Result.success("test");
    Result<String> result2         = Result.success("test");
    Result<String> resultDifferent = Result.success("different");

    // Reflexivity.
    assertTrue(result1.equals(result1), "Result should be equal to itself.");

    // Equivalence.
    assertTrue(result1.equals(result2), "Results with identical payloads should be equal.");
    assertEquals(result1.hashCode(), result2.hashCode(), "Equal results should have identical hash codes.");

    // Inequality based on different payloads.
    assertFalse(result1.equals(resultDifferent), "Results with different payloads should not be equal.");

    // Comparison with null and different types.
    assertFalse(result1.equals(null), "Result should not be equal to null.");
    assertFalse(result1.equals("some string"), "Result should not be equal to a different type.");
  }

  /**
   * Tests the equals and hashCode methods for failure results. Since error
   * messages are ignored in equals, two failure results with different error
   * messages should be considered equal.
   */
  @Test
  public void testEqualsAndHashCodeForFailureResults()
  {
    Result<String> failure1 = Result.failure("error one");
    Result<String> failure2 = Result.failure("error two");

    // They are equal because only the status and payload (null) are compared.
    assertTrue(failure1.equals(failure2), "Failure results should be equal despite different error messages.");
    assertEquals(failure1.hashCode(), failure2.hashCode(), "Hash codes should match for equal failure results.");

    // Failure results should not equal a successful result.
    Result<String> successResult = Result.success("test");
    assertFalse(failure1.equals(successResult), "Failure and success results should not be equal.");
  }
}
