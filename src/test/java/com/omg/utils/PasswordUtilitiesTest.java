package com.omg.utils;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Base64;

import com.omg.types.Result;
import org.junit.jupiter.api.Test;

public class PasswordUtilitiesTest
{
  @Test
  public void testGenerateSalt()
  {
    // Generate two salts and ensure they are well-formed.
    String sSalt1 = PasswordUtilities.generateSalt();
    String sSalt2 = PasswordUtilities.generateSalt();

    // They should not be null or empty.
    assertNotNull(sSalt1, "Generated salt should not be null.");
    assertNotNull(sSalt2, "Generated salt should not be null.");
    assertFalse(sSalt1.isEmpty(), "Generated salt should not be empty.");
    assertFalse(sSalt2.isEmpty(), "Generated salt should not be empty.");

    // By chance, two generated salts should not be identical.
    assertNotEquals(sSalt1, sSalt2, "Two generated salts should be different.");

    // Base64-encoded 16 bytes of salt should be 24 characters long.
    assertEquals(24, sSalt1.length(), "A Base64-encoded 16-byte salt should be 24 characters long.");
  }

  @Test
  public void testDeterministicHash()
  {
    String sPassword = "StrongPassword123";
    String sSalt     = "RandomSaltValue";

    // Generate the hash twice.
    Result<String> result1 = PasswordUtilities.hashPassword(sPassword, sSalt);
    Result<String> result2 = PasswordUtilities.hashPassword(sPassword, sSalt);

    // Both results must indicate success.
    assertTrue(result1.succeeded(), "Hash generation should succeed for valid input.");
    assertTrue(result2.succeeded(), "Hash generation should succeed for valid input.");

    // Retrieve the payloads (using Optional#get because we've asserted success).
    String sHash1 = result1.getValue().get();
    String sHash2 = result2.getValue().get();

    // The hashes must exactly match for the same password and salt.
    assertEquals(sHash1, sHash2, "The hash must be deterministic for identical password and salt.");
  }

  @Test
  public void testDifferentSaltsProduceDifferentHashes()
  {
    String sPassword = "StrongPassword123";
    String sSalt1    = "SaltOne";
    String sSalt2    = "SaltTwo";

    Result<String> result1 = PasswordUtilities.hashPassword(sPassword, sSalt1);
    Result<String> result2 = PasswordUtilities.hashPassword(sPassword, sSalt2);

    assertTrue(result1.succeeded(), "Hash generation should succeed with the first salt.");
    assertTrue(result2.succeeded(), "Hash generation should succeed with the second salt.");

    String sHash1 = result1.getValue().get();
    String sHash2 = result2.getValue().get();

    // Changing the salt must produce a different hash.
    assertNotEquals(sHash1, sHash2, "Different salts should produce distinct hashes.");
  }

  @Test
  public void testDifferentPasswordsProduceDifferentHashes()
  {
    String sPassword1 = "PasswordOne";
    String sPassword2 = "PasswordTwo";
    String sSalt      = "RandomSaltValue";

    Result<String> result1 = PasswordUtilities.hashPassword(sPassword1, sSalt);
    Result<String> result2 = PasswordUtilities.hashPassword(sPassword2, sSalt);

    assertTrue(result1.succeeded(), "Hash generation should succeed for the first password.");
    assertTrue(result2.succeeded(), "Hash generation should succeed for the second password.");

    String sHash1 = result1.getValue().get();
    String sHash2 = result2.getValue().get();

    // Different passwords (even with the same salt) produce different hashes.
    assertNotEquals(sHash1, sHash2, "Distinct passwords should yield distinct hashes when using the same salt.");
  }

  @Test
  public void testEmptyPasswordAndSalt()
  {
    String sPassword = "";
    String sSalt     = "";

    Result<String> result1 = PasswordUtilities.hashPassword(sPassword, sSalt);
    Result<String> result2 = PasswordUtilities.hashPassword(sPassword, sSalt);

    assertTrue(result1.succeeded(), "Hash generation should succeed with empty values.");
    assertTrue(result2.succeeded(), "Hash generation should succeed with empty values.");

    String sHash1 = result1.getValue().get();
    String sHash2 = result2.getValue().get();

    // Even empty inputs produce a deterministic hash.
    assertEquals(sHash1, sHash2, "The hash must be deterministic even with empty password and salt.");
  }

  @Test
  public void testBase64DecodedHashLength()
  {
    String sPassword = "AnotherPassword";
    String sSalt     = "AnotherSalt";

    Result<String> result = PasswordUtilities.hashPassword(sPassword, sSalt);
    assertTrue(result.succeeded(), "Hash generation should succeed for valid input.");

    String sHash       = result.getValue().get();
    byte[] decodedHash = Base64.getDecoder().decode(sHash);

    // A SHA-256 digest produces 32 bytes.
    assertEquals(32, decodedHash.length, "The decoded SHA-256 hash should be 32 bytes long.");
  }

  @Test
  public void testNullPassword()
  {
    String sSalt = "ValidSalt";

    // Passing a null password should be caught and returned as a failure.
    Result<String> result = PasswordUtilities.hashPassword(null, sSalt);
    assertTrue(result.failed(), "A null password should result in a failed Result.");

    // Ensure there's an error message detailing the failure.
    assertFalse(result.getErrorMessage().isEmpty(), "The error message should not be empty for a failed Result.");
  }

  @Test
  public void testNullSalt()
  {
    String sPassword = "ValidPassword";

    // A null salt should also trigger a failure Result.
    Result<String> result = PasswordUtilities.hashPassword(sPassword, null);
    assertTrue(result.failed(), "A null salt should result in a failed Result.");

    // Validate that an error message is provided.
    assertFalse(result.getErrorMessage().isEmpty(), "The error message should not be empty for a failed Result.");
  }

  @Test
  public void testPasswordEncryption() {
    // Normal password encryption
    String password = "MySecurePass123";
    String encrypted = PasswordUtilities.encryptPassword(password);
    assertNotNull(encrypted, "Encrypted password should not be null");
    assertNotEquals(password, encrypted, "Encrypted password should be different from original");
    assertTrue(Base64.getDecoder().decode(encrypted).length > 0, "Encrypted password should be valid Base64");

    // Empty password
    String emptyPassword = "";
    String encryptedEmpty = PasswordUtilities.encryptPassword(emptyPassword);
    assertNotNull(encryptedEmpty, "Encrypted empty password should not be null");
    assertNotEquals(emptyPassword, encryptedEmpty, "Encrypted empty password should be different from original");

    // Special characters
    String specialPassword = "!@#$%^&*()_+";
    String encryptedSpecial = PasswordUtilities.encryptPassword(specialPassword);
    assertNotNull(encryptedSpecial, "Encrypted special characters password should not be null");
    assertNotEquals(specialPassword, encryptedSpecial, "Encrypted special password should be different from original");
  }

  @Test
  public void testPasswordDecryption() {
    // Normal password encryption and decryption
    String originalPassword = "MySecurePass123";
    String encrypted = PasswordUtilities.encryptPassword(originalPassword);
    String decrypted = PasswordUtilities.decryptPassword(encrypted);
    assertEquals(originalPassword, decrypted, "Decrypted password should match original");

    // Empty password
    String emptyPassword = "";
    String encryptedEmpty = PasswordUtilities.encryptPassword(emptyPassword);
    String decryptedEmpty = PasswordUtilities.decryptPassword(encryptedEmpty);
    assertEquals(emptyPassword, decryptedEmpty, "Decrypted empty password should match original");

    // Special characters
    String specialPassword = "!@#$%^&*()_+";
    String encryptedSpecial = PasswordUtilities.encryptPassword(specialPassword);
    String decryptedSpecial = PasswordUtilities.decryptPassword(encryptedSpecial);
    assertEquals(specialPassword, decryptedSpecial, "Decrypted special password should match original");
  }
}
