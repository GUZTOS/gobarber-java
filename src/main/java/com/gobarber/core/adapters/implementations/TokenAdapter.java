package com.gobarber.core.adapters.implementations;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.gobarber.core.adapters.models.ITokenAdapter;

import static com.gobarber.shared.constants.CoreConstants.JWT_HEADER_JSON;
import static com.gobarber.shared.constants.CoreConstants.JWT_ALGORITHM;
import static com.gobarber.shared.constants.CoreConstants.DEFAULT_JWT_SECRET;
import static com.gobarber.shared.constants.CoreConstants.DEFAULT_JWT_EXPIRATION_SECONDS;

import com.gobarber.core.config.EnvConfig;

public class TokenAdapter implements ITokenAdapter {
  private final String secret;
  private final long expirationSeconds;

  public TokenAdapter() {
    this(EnvConfig.getString("JWT_SECRET", DEFAULT_JWT_SECRET),
        EnvConfig.getInt("JWT_EXPIRATION_SECONDS", DEFAULT_JWT_EXPIRATION_SECONDS));
  }

  public TokenAdapter(String secret, long expirationSeconds) {
    this.secret = secret;
    this.expirationSeconds = expirationSeconds;
  }

  @Override
  public String createToken(String payload) {
    long exp = Instant.now().getEpochSecond() + expirationSeconds;
    String headerJson = JWT_HEADER_JSON;
    String payloadJson = "{\"payload\":\"" + payload + "\",\"exp\":" + exp + "}";

    String encodedHeader = base64UrlEncode(headerJson.getBytes(StandardCharsets.UTF_8));
    String encodedPayload = base64UrlEncode(payloadJson.getBytes(StandardCharsets.UTF_8));
    String content = encodedHeader + "." + encodedPayload;
    String signature = sign(content);

    return content + "." + signature;
  }

  @Override
  public Optional<String> verifyToken(String token) {
    try {
      String[] parts = token.split("\\.");

      if (parts.length != 3)
        return Optional.empty();

      String content = parts[0] + "." + parts[1];

      if (!sign(content).equals(parts[2]))
        return Optional.empty();

      String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
      long exp = extractExp(payloadJson);

      if (Instant.now().getEpochSecond() > exp)
        return Optional.empty();

      return Optional.of(extractPayload(payloadJson));
    } catch (Exception error) {
      return Optional.empty();
    }
  }

  private String sign(String data) {
    try {
      Mac mac = Mac.getInstance(JWT_ALGORITHM);
      mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), JWT_ALGORITHM));

      return base64UrlEncode(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    } catch (Exception error) {
      throw new RuntimeException("Error signing JWT", error);
    }
  }

  private String base64UrlEncode(byte[] bytes) {
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  private String extractPayload(String json) {
    return json.split("\"payload\":\"")[1].split("\"")[0];
  }

  private long extractExp(String json) {
    return Long.parseLong(json.split("\"exp\":")[1].replace("}", "").trim());
  }
}
