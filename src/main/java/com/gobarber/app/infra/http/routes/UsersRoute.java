package com.gobarber.app.infra.http.routes;

import com.sun.net.httpserver.HttpServer;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import com.gobarber.core.factories.UserFactory;

import com.gobarber.app.ports.HttpRequest;
import com.gobarber.app.ports.HttpResponse;

import com.gobarber.app.utils.JsonMapper;

public class UsersRoute {
  public static void register(HttpServer server, UserFactory.UserModule userModule) {
    server.createContext("/users", exchange -> {
      try {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
          sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");

          return;
        }

        String rawBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> parsedBody = JsonMapper.parseBody(rawBody);

        HttpResponse response = userModule.createUserController().execute(new HttpRequest(parsedBody));
        String jsonResponse = JsonMapper.toJson(response.body());

        sendJson(exchange, response.statusCode(), jsonResponse);

      } catch (Exception exception) {
        sendJson(exchange, 500, "{\"error\":\"Internal Server Error\"}");
      }
    });
  }

  private static void sendJson(com.sun.net.httpserver.HttpExchange exchange, int status, String json)
      throws java.io.IOException {
    byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

    exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
    exchange.sendResponseHeaders(status, bytes.length);
    exchange.getResponseBody().write(bytes);
    exchange.close();
  }
}
