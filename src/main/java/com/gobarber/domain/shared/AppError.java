package com.gobarber.domain.shared;

import static com.gobarber.shared.constants.DomainConstants.DEFAULT_HTTP_STATUS_CODE;

public abstract class AppError extends RuntimeException {
  public final Enum<?> reason;
  public final int status;

  protected AppError(Enum<?> reason, String message, int status) {
    super(message);

    this.reason = reason;
    this.status = status;
  }

  // Overload without passing the HTTP status code
  protected AppError(Enum<?> reason, String message) {
    this(reason, message, DEFAULT_HTTP_STATUS_CODE);
  }
}
