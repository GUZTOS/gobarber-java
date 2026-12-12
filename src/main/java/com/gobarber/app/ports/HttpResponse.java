package com.gobarber.app.ports;

public record HttpResponse(int statusCode, Object body) {
  public static HttpResponse status(int code, Object body) {
    return new HttpResponse(code, body);
  }
}
