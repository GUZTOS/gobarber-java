package com.gobarber.app.ports;

import java.util.Map;

public record HttpRequest(Map<String, String> body, Map<String, String> headers) {
  public HttpRequest(Map<String, String> body) {
    this(body, Map.of());
  }
}
