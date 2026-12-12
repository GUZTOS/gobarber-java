package com.gobarber.core.adapters.implementations;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TokenAdapterTest {
  private final String id = "user-uuid-123";
  private TokenAdapter sut;

  @BeforeEach
  void setUp() {
    sut = new TokenAdapter("gobarber-test-secret", 900);
  }

  @Test
  void shouldCreateAndVerifyValidToken() {
    String token = sut.createToken(id);

    assertNotNull(token);
    assertEquals(3, token.split("\\.").length); 
    
    var verifiedPayload = sut.verifyToken(token);
    
    assertTrue(verifiedPayload.isPresent());
    assertEquals(id, verifiedPayload.get());
  }

  @Test
  void shouldReturnEmptyWhenTokenSignatureIsTampered() {
    String token = sut.createToken(id);
    String tamperedToken = token + "a"; 
    
    var verifiedPayload = sut.verifyToken(tamperedToken);
    
    assertTrue(verifiedPayload.isEmpty());
  }

  @Test
  void shouldReturnEmptyWhenTokenIsSignedWithDifferentSecret() {
    String token = sut.createToken(id);

    TokenAdapter otherAdapter = new TokenAdapter("anothersecret", 900);

    var verifiedPayload = otherAdapter.verifyToken(token);
    
    assertTrue(verifiedPayload.isEmpty());
  }

  @Test
  void shouldReturnEmptyWhenTokenIsExpired() {
    TokenAdapter expiredAdapter = new TokenAdapter("gobarber-test-secret", -10);
    String expiredToken = expiredAdapter.createToken(id);
    var verifiedPayload = sut.verifyToken(expiredToken);
    
    assertTrue(verifiedPayload.isEmpty());
  }
}
