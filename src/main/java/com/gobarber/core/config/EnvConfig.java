package com.gobarber.core.config;

public final class EnvConfig {
  private EnvConfig() {}

  public static String getString(String key, String defaultValue) {
    String value = System.getenv(key);

    return (value != null && !value.isBlank()) ? value : defaultValue;
  }

  public static int getInt(String key, int defaultValue) {
    String value = System.getenv(key);

    if (value != null && !value.isBlank()) {
      try {
        return Integer.parseInt(value);
      } catch (NumberFormatException ignored) {
      }
    }

    return defaultValue;
  }
}
