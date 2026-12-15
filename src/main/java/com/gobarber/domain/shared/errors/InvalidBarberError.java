package com.gobarber.domain.shared.errors;

import com.gobarber.domain.shared.AppError;

public class InvalidBarberError extends AppError {
  public enum Reason {
    EMPTY_PROPS, MISSING_ID
  }

  public InvalidBarberError(Reason reason, String message) {
    super(reason, message);
  }

  public static InvalidBarberError emptyProps() {
    return new InvalidBarberError(Reason.EMPTY_PROPS, "You need to provide at least one information to update.");
  }

  public static InvalidBarberError missingId() {
    return new InvalidBarberError(Reason.MISSING_ID, "You need to provide an ID to update.");
  }
}
