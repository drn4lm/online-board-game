package com.omg.profile;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

import com.omg.types.Result;

public class PasswordUtilities
{
  public static String generateSalt()
  {
    byte[]       salt   = new byte[16];
    SecureRandom random = new SecureRandom();
    random.nextBytes(salt);
    return Base64.getEncoder().encodeToString(salt);
  }

  public static Result<String> hashPassword(String sPassword, String sSalt)
  {
    try
    {
      int uiIterationCount = 3;     // Number of iterations (higher = slower, more secure).
      int uiMemoryCost     = 65536; // Memory cost in bytes (64 KB for simplicity).

      byte[] passwordBytes = (sPassword + sSalt).getBytes();
      byte[] hash          = passwordBytes;

      // Simulate memory-hard process by repeatedly hashing and XORing.
      for (int i = 0; i < uiIterationCount; ++i)
      {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        hash = digest.digest(hash);               // Hashing.
        hash = xorWithMemory(hash, uiMemoryCost); // XOR with "memory buffer".
      }

      return Result.success(Base64.getEncoder().encodeToString(hash)); // Encoding hash for storage.
    } catch (Exception e)
    {
      Result.failure("Error while hashing password: " + e.getMessage());
    }
    return Result.failure("Failed to generate password hash due to an unknown error.");
  }

  private static byte[] xorWithMemory(byte[] data, int uiMemoryCost)
  {
    byte[] memoryBuffer = new byte[uiMemoryCost];
    new SecureRandom().nextBytes(memoryBuffer); // Simulate a memory buffer.

    byte[] result = Arrays.copyOf(data, data.length); // Copy input for modification.
    for (int i = 0; i < data.length; ++i)
    {
      result[i] ^= memoryBuffer[i % uiMemoryCost]; // XOR with buffer.
    }

    return result;
  }
}
