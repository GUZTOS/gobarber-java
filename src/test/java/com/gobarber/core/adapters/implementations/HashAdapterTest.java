package com.gobarber.core.adapters.implementations;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.shared.BaseTest;

class HashAdapterTest extends BaseTest<HashAdapter> {
  @BeforeEach
  void setUp() {
    this.sut = new HashAdapter(1000);
  }

  @Test
  void shouldGenerateDifferentHashesForSamePayload() {
    String hash1 = this.sut.generateHash(password);
    String hash2 = this.sut.generateHash(password);

    assertNotNull(hash1);
    assertNotEquals(password, hash1);
    assertNotEquals(hash1, hash2);
  }

  @Test
  void shouldReturnTrueWhenPayloadMatchesHash() {
    String hashed = this.sut.generateHash(password);

    assertTrue(this.sut.compareHash(password, hashed));
  }

  @Test
  void shouldReturnFalseWhenPayloadDoesNotMatchOrHashIsMalformed() {
    String hashed = sut.generateHash(password);

    assertFalse(this.sut.compareHash("wrongpassword", hashed));
    assertFalse(this.sut.compareHash(password, "invalidhash"));
    assertFalse(this.sut.compareHash(null, hashed));
  }
}
