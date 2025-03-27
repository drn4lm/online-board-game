package com.omg.types;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

public class ResultTest
{
  @Test
  public void testResultSuccess()
  {
    Result result = new Result(ResultEnum.SUCCESS);

    assertTrue(result.succeeded(), "Result should indicate success.");
    assertFalse(result.failed(), "Result should not indicate failure.");

    Result resultBool = new Result(true);

    assertTrue(resultBool.succeeded(), "Result should indicate success.");
    assertFalse(resultBool.failed(), "Result should not indicate failure.");
  }

  @Test
  public void testResultFailure()
  {
    Result result = new Result(ResultEnum.FAILURE);

    assertFalse(result.succeeded(), "Result should not indicate success.");
    assertTrue(result.failed(), "Result should indicate failure.");

    Result resultBool = new Result(false);

    assertFalse(resultBool.succeeded(), "Result should not indicate success.");
    assertTrue(resultBool.failed(), "Result should indicate failure.");
  }

  @Test
  public void testEqualsAndHashCode()
  {
    Result result1 = new Result(ResultEnum.SUCCESS);
    Result result2 = new Result(ResultEnum.SUCCESS);
    Result result3 = new Result(ResultEnum.FAILURE);

    assertEquals(result1, result2, "Results with the same enum value should be equal.");
    assertNotEquals(result1, result3, "Results with different enum values should not be equal.");

    assertEquals(result1.hashCode(), result2.hashCode(), "Hash codes for equal results should be the same.");
    assertNotEquals(result1.hashCode(), result3.hashCode(), "Hash codes for different results should be different.");
  }

  @Test
  public void testAssertSuccess()
  {
    Result result = new Result(ResultEnum.SUCCESS);

    assertTrue(result.succeeded(), "Result should indicate success.");

    try
    {
      result.assertSuccess("Should not throw exception");
    } catch (Result.ResultException e)
    {
      // This block should not be executed.
      assertTrue(false, "Exception should not be thrown for successful result.");
    }
  }

  @Test
  public void testAssertFailure()
  {
    Result result = new Result(ResultEnum.FAILURE);

    assertTrue(result.failed(), "Result should indicate failure.");

    Result.ResultException exception = assertThrows(Result.ResultException.class, () ->
    {
      result.assertSuccess("Should throw exception.");
    });

    assertEquals("Should throw exception.", exception.getMessage(), "Exception message should match the expected message.");
  }
}
