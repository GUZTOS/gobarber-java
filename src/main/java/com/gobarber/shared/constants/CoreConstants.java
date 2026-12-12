package com.gobarber.shared.constants;

public final class CoreConstants {
  private CoreConstants() {}

  public static final String HASH_ALGORITHM = "PBKDF2WithHmacSHA256";
  public static final int HASH_KEY_LENGTH = 256;
  public static final int SALT_LENGTH_BYTES = 16;

  public static final String JWT_ALGORITHM = "HmacSHA256";
  public static final String JWT_HEADER_JSON = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";

  // Fallback
  public static final String DEFAULT_JWT_SECRET = "gobarber-2.0-dev-secret";
  public static final int DEFAULT_JWT_EXPIRATION_SECONDS = 900; // 15 minutes
  public static final int DEFAULT_HASH_ITERATIONS = 10000;
}
