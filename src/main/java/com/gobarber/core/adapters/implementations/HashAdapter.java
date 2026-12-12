package com.gobarber.core.adapters.implementations;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import com.gobarber.core.adapters.models.IHashAdapter;

import static com.gobarber.shared.constants.CoreConstants.HASH_KEY_LENGTH;
import static com.gobarber.shared.constants.CoreConstants.HASH_ALGORITHM;
import static com.gobarber.shared.constants.CoreConstants.SALT_LENGTH_BYTES;
import static com.gobarber.shared.constants.CoreConstants.DEFAULT_HASH_ITERATIONS;

import com.gobarber.core.config.EnvConfig;

public class HashAdapter implements IHashAdapter {
  private final int iterations;

  public HashAdapter() {
    this(EnvConfig.getInt("HASH_ITERATIONS", DEFAULT_HASH_ITERATIONS));
  }

  public HashAdapter(int iterations) {
    this.iterations = iterations;
  }

  @Override
  public String generateHash(String payload) {
    try {
      byte[] salt = new byte[SALT_LENGTH_BYTES];
      new SecureRandom().nextBytes(salt);

      byte[] hash = hashWithSalt(payload, salt);
      String saltBase64 = Base64.getEncoder().encodeToString(salt);
      String hashBase64 = Base64.getEncoder().encodeToString(hash);

      return saltBase64 + ":" + hashBase64;
    } catch (Exception error) {
      throw new RuntimeException("Error generating password hash", error);
    }
  }

  @Override
  public boolean compareHash(String payload, String hashed) {
    try {
      if (payload == null || hashed == null)
        return false;

      String[] parts = hashed.split(":");

      if (parts.length != 2)
        return false;

      byte[] salt = Base64.getDecoder().decode(parts[0]);
      byte[] expectedHash = Base64.getDecoder().decode(parts[1]);
      byte[] actualHash = hashWithSalt(payload, salt);

      return MessageDigest.isEqual(expectedHash, actualHash);
    } catch (Exception error) {
      return false;
    }
  }

  private byte[] hashWithSalt(String payload, byte[] salt) throws Exception {
    PBEKeySpec spec = new PBEKeySpec(payload.toCharArray(), salt, iterations, HASH_KEY_LENGTH);
    SecretKeyFactory factory = SecretKeyFactory.getInstance(HASH_ALGORITHM);

    return factory.generateSecret(spec).getEncoded();
  }
}
