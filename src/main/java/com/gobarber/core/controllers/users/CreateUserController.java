package com.gobarber.core.controllers.users;

import java.util.Map;

import com.gobarber.app.ports.HttpRequest;
import com.gobarber.app.ports.HttpResponse;

import com.gobarber.domain.services.users.CreateUserService;

import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.AppError;

public class CreateUserController {
  private final CreateUserService createUserService;

  public CreateUserController(CreateUserService createUserService) {
    this.createUserService = createUserService;
  }

  public HttpResponse execute(HttpRequest request) {
    try {
      Map<String, String> body = request.body();

      var serviceRequest = new CreateUserService.Request(body.get("name"), body.get("email"), body.get("password"), body.get("location"));

      var result = this.createUserService.handle(serviceRequest);

      if (result instanceof Either.Left<AppError, CreateUserService.Response> left) {
        AppError error = left.value();

        return HttpResponse.status(error.status, Map.of("error", error.getMessage()));
      }

      var responseData = ((Either.Right<AppError, CreateUserService.Response>) result).value();

      return HttpResponse.status(201, responseData);
    } catch (AppError error) {
      return HttpResponse.status(error.status, Map.of("error", error.getMessage()));
    } catch (Exception exception) {
      return HttpResponse.status(500, Map.of("error", "Internal Server Error"));
    }
  }
}
