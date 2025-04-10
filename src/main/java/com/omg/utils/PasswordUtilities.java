package com.omg.utils;

import com.omg.types.Result;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

/**
 * Utility class for password hashing using a custom memory-hard hash function
 * inspired by Argon2. Provides methods for hashing passwords securely and
 * performing memory-intensive operations.
 *
 * @version 1.0.0
 */
public class PasswordUtilities
{
  /**
   * Generates a random salt as a Base64-encoded string. Uses 16 bytes of
   * randomness.
   *
   * @return A Base64-encoded random salt.
   */
  public static String generateSalt()
  {
    byte[]       salt   = new byte[16];
    SecureRandom random = new SecureRandom();
    random.nextBytes(salt);
    return Base64.getEncoder().encodeToString(salt);
  }

  /**
   * Hashes a password using a custom memory-hard hashing algorithm inspired by
   * Argon2. The hash is based on multiple iterations of memory mixing and
   * deterministic indexing.
   *
   * @param sPassword The user's plaintext password.
   * @param sSalt     A unique cryptographic salt used to protect against rainbow
   *                  table attacks.
   * @return A {@link Result} containing the Base64-encoded password hash, or an
   *         error message if hashing fails.
   */
  public static Result<String> hashPassword(String sPassword, String sSalt)
  {
    try
    {
      // Parameters (feel free to adjust these as needed)
      final int uiIterationCount    = 3;                                        // Number of full-memory mixing iterations.
      final int uiMemoryCostInBytes = 65536;                                    // Total memory cost in bytes (e.g. 64 KB).
      final int uiBlockSizeInBytes  = 32;                                       // Block size in bytes (matches SHA-256 output).
      final int uiBlockCount        = uiMemoryCostInBytes / uiBlockSizeInBytes; // Total number of blocks.

      // Allocate a memory buffer as an array of byte arrays.
      byte[][] memory = new byte[uiBlockCount][];

      // Create a SHA-256 message digest.
      MessageDigest digest = MessageDigest.getInstance("SHA-256");

      // ----- Memory Initialization -----
      // For each block, compute:
      // block[i] = SHA-256(sPassword || sSalt || intToBytes(i))
      // This ensures the initialization is deterministic.
      for (int i = 0; i < uiBlockCount; ++i)
      {
        digest.reset();
        digest.update(sPassword.getBytes(StandardCharsets.UTF_8));
        digest.update(sSalt.getBytes(StandardCharsets.UTF_8));
        digest.update(intToBytes(i));

        memory[i] = digest.digest();
      }

      // ----- Memory Mixing -----
      // For a defined number of iterations, mix each block
      // with another block chosen deterministically based on its own value.
      for (int iter = 0; iter < uiIterationCount; ++iter)
      {
        for (int i = 0; i < uiBlockCount; ++i)
        {
          byte[] currentBlock = memory[i];

          // Derive a pseudorandom index from the current block.
          int uiOtherIndex = byteArrayToInt(currentBlock) % uiBlockCount;
          if (uiOtherIndex < 0)
          {
            uiOtherIndex += uiBlockCount; // Ensure a non-negative index.
          }

          // XOR the current block with the block at the derived index.
          byte[] xorResult = xorBlocks(currentBlock, memory[uiOtherIndex]);

          // Rehash: new block = SHA-256(xorResult || intToBytes(i))
          digest.reset();
          digest.update(xorResult);
          digest.update(intToBytes(i));

          memory[i] = digest.digest();
        }
      }

      // ----- Final Hash Calculation -----
      // Combine all mixed memory blocks (in a deterministic way)
      // to produce a final hash.
      digest.reset();
      for (int i = 0; i < uiBlockCount; ++i)
      {
        digest.update(memory[i]);
      }
      byte[] finalHash = digest.digest();

      // Return the Base64-encoded final hash.
      return Result.success(Base64.getEncoder().encodeToString(finalHash));
    } catch (Exception e)
    {
      return Result.failure(e.getMessage());
    }
  }

  /**
   * Performs a byte-wise XOR operation between two byte arrays. The operation is
   * performed up to the minimum length of the two arrays.
   *
   * @param a The first byte array.
   * @param b The second byte array.
   * @return A byte array containing the result of the XOR operation.
   */
  private static byte[] xorBlocks(byte[] a, byte[] b)
  {
    int    uiLength = Math.min(a.length, b.length);
    byte[] result   = new byte[uiLength];
    for (int i = 0; i < uiLength; ++i)
    {
      result[i] = (byte) (a[i] ^ b[i]);
    }
    return result;
  }

  /**
   * Converts an integer value into a 4-byte array representation. Useful for
   * encoding numerical values into byte-based hashing processes.
   *
   * @param iValue The integer to convert.
   * @return A 4-byte array representing the integer value.
   */
  private static byte[] intToBytes(int iValue)
  {
    return ByteBuffer.allocate(4).putInt(iValue).array();
  }

  /**
   * Converts the first 4 bytes of a byte array into an integer value. If the
   * input array is shorter than 4 bytes, returns 0 by default.
   *
   * @param bytes The byte array to convert.
   * @return The integer value represented by the first 4 bytes.
   */
  private static int byteArrayToInt(byte[] bytes)
  {
    if (bytes.length < 4)
      return 0;
    return ByteBuffer.wrap(bytes).getInt();
  }
  // AES-128 encryption key
  private static final String ENCRYPTION_KEY = "EncryptedKey2025";
  private static final String ALGORITHM = "AES";

  /**
   * Encrypts a password using AES encryption
   * @param plainPassword password to encrypt
   * @return Base64 encoded encrypted password, or null if encryption fails
   */
  public static String encryptPassword(String plainPassword) {
    try {
      // Create a new encryption key and initialize the encryption cipher
      SecretKeySpec secretKey = new SecretKeySpec(ENCRYPTION_KEY.getBytes(StandardCharsets.UTF_8), ALGORITHM);
      Cipher cipher = Cipher.getInstance(ALGORITHM);
      cipher.init(Cipher.ENCRYPT_MODE, secretKey);

      // Base64 conversion for storage of the encrypted contents
      byte[] encryptedBytes = cipher.doFinal(plainPassword.getBytes());
      return Base64.getEncoder().encodeToString(encryptedBytes);
    } catch (Exception e) {
      e.printStackTrace();
      return null;
    }
  }

  /**
   * Decrypts an encrypted password using AES decryption
   * @param encryptedPassword Base64 encoded encrypted password
   * @return decrypted password, or null if decryption fails
   */
  public static String decryptPassword(String encryptedPassword) {
    try {
      // Create same encryption key in encryptPassword() and initialize the decryption cipher
      SecretKeySpec secretKey = new SecretKeySpec(ENCRYPTION_KEY.getBytes(StandardCharsets.UTF_8), ALGORITHM);
      Cipher cipher = Cipher.getInstance(ALGORITHM);
      cipher.init(Cipher.DECRYPT_MODE, secretKey);

      // String conversion from Base64
      byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedPassword));
      return new String(decryptedBytes);
    } catch (Exception e) {
      e.printStackTrace();
      return null;
    }
  }
}
