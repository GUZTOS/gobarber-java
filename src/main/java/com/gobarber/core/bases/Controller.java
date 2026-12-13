package com.gobarber.core.bases;

import java.util.Map;

import com.gobarber.domain.bases.Service;

import com.gobarber.app.ports.HttpRequest;
import com.gobarber.app.ports.HttpResponse;

import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.AppError;

public abstract class Controller<S extends Service<?, ?, ?, ?, ?>> {
  protected final S service;

  protected Controller(S service) {
    this.service = service;
  }

  public abstract HttpResponse execute(HttpRequest request);

  protected <T> HttpResponse evaluate(Either<AppError, T> result, int successStatus) {
    if (result instanceof Either.Left<AppError, T> left) {
      AppError error = left.value();

      return HttpResponse.status(error.status, Map.of("error", error.getMessage()));
    }

    T data = ((Either.Right<AppError, T>) result).value();

    return HttpResponse.status(successStatus, data);
  }
}
