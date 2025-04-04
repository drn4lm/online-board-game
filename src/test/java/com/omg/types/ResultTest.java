package com.omg.types;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import java.util.Optional;

public class ResultTest
{
  @Test
  public void testResultEnumConstructor()
  {
    Result<String> result = new Result<>(ResultEnum.SUCCESS, "Payload");

    assertTrue(result.succeeded(), "Result should indicate success.");
    assertFalse(result.failed(), "Result should not indicate failure.");
    assertEquals(Optional.of("Payload"), result.getValue(), "Payload should match.");
  }

  @Test
  public void testBooleanConstructor()
  {
    Result<Void> successResult = new Result<>(true, null);
    Result<Void> failureResult = new Result<>(false, null);

    assertTrue(successResult.succeeded(), "Result should indicate success.");
    assertFalse(successResult.failed(), "Result should not indicate failure.");

    assertFalse(failureResult.succeeded(), "Result should not indicate success.");
    assertTrue(failureResult.failed(), "Result should indicate failure.");
  }

  @Test
  public void testValueHandling()
  {
    Result<Integer> result = new Result<>(ResultEnum.SUCCESS, 42);

    assertTrue(result.succeeded(), "Result should indicate success.");
    assertEquals(Optional.of(42), result.getValue(), "Payload value should be 42.");

    Result<Integer> emptyResult = new Result<>(ResultEnum.SUCCESS, null);
    assertTrue(emptyResult.getValue().isEmpty(), "Payload should be empty when null is passed.");
  }

  @Test
  public void testEqualsAndHashCode()
  {
    Result<String> result1 = new Result<>(ResultEnum.SUCCESS, "Data");
    Result<String> result2 = new Result<>(ResultEnum.SUCCESS, "Data");
    Result<String> result3 = new Result<>(ResultEnum.FAILURE, "Data");

    assertEquals(result1, result2, "Results with the same enum value and payload should be equal.");
    assertNotEquals(result1, result3, "Results with different enum values should not be equal.");

    assertEquals(result1.hashCode(), result2.hashCode(), "Hash codes for equal results should be the same.");
    assertNotEquals(result1.hashCode(), result3.hashCode(), "Hash codes for different results should be different.");
  }

  @Test
  public void testAssertSuccess()
  {
    Result<Void> successResult = new Result<>(ResultEnum.SUCCESS);

    assertDoesNotThrow(() -> successResult.assertSuccess("This should not throw"), "assertSuccess should not throw an exception for a success result.");
  }

  @Test
  public void testAssertFailure()
  {
    Result<Void> failureResult = new Result<>(ResultEnum.FAILURE);

    Result.ResultException exception = assertThrows(Result.ResultException.class, () -> failureResult.assertSuccess("Failure should throw an exception"));

    assertEquals("Failure should throw an exception", exception.getMessage(), "Exception message should match the expected message.");
  }

  @Test
  public void testIgnoreResult()
  {
    Result<Void> result = new Result<>(ResultEnum.SUCCESS);

    // Call ignoreResult and ensure no exceptions or changes occur
    result.ignoreResult();

    assertTrue(result.succeeded(), "Result should remain successful after ignoring.");
  }

  @Test
  public void testConstructorEdgeCases()
  {
    Result<Void> nullResultEnum = new Result<>(null, null);

    assertFalse(nullResultEnum.succeeded(), "Null ResultEnum should not indicate success.");
    assertFalse(nullResultEnum.failed(), "Null ResultEnum should not indicate failure.");
    assertTrue(nullResultEnum.getValue().isEmpty(), "Payload should be empty for null input.");
  }
}
