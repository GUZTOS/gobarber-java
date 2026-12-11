package com.gobarber.domain.shared.errors;

import com.gobarber.domain.shared.AppError;

public class InvalidUserError extends AppError {
  public enum Reason {
    EMPTY_PROPS, MISSING_ID
  }

  public InvalidUserError(Reason reason, String message) {
    super(reason, message);
  }

  public static InvalidUserError emptyProps() {
    return new InvalidUserError(Reason.EMPTY_PROPS, "You need to provide at least one information to update.");
  }

  public static InvalidUserError missingId() {
    return new InvalidUserError(Reason.MISSING_ID, "You need to provide an ID to update.");
  }
}
