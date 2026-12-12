package com.gobarber.core.adapters.implementations;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HashAdapterTest {
  private final String password = "johndoe";
  private HashAdapter sut;

  @BeforeEach
  void setUp() {
    sut = new HashAdapter(1000);
  }

  @Test
  void shouldGenerateDifferentHashesForSamePayload() {
    String hash1 = sut.generateHash("12345678");
    String hash2 = sut.generateHash("12345678");

    assertNotNull(hash1);
    assertNotEquals("12345678", hash1);
    assertNotEquals(hash1, hash2);
  }

  @Test
  void shouldReturnTrueWhenPayloadMatchesHash() {
    String hashed = sut.generateHash(password);

    assertTrue(sut.compareHash(password, hashed));
  }

  @Test
  void shouldReturnFalseWhenPayloadDoesNotMatchOrHashIsMalformed() {
    String hashed = sut.generateHash(password);

    assertFalse(sut.compareHash("wrongpassword", hashed));
    assertFalse(sut.compareHash(password, "invalidhash"));
    assertFalse(sut.compareHash(null, hashed));
  }
}
