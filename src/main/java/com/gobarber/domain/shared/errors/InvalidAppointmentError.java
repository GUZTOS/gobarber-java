package com.gobarber.domain.shared.errors;

import com.gobarber.domain.shared.AppError;

public class InvalidAppointmentError extends AppError {
  public enum Reason {
    EMPTY_PROPS, MISSING_ID
  }

  public InvalidAppointmentError(Reason reason, String message) {
    super(reason, message);
  }

  public static InvalidAppointmentError emptyProps() {
    return new InvalidAppointmentError(Reason.EMPTY_PROPS, "You need to provide at least one information to update.");
  }

  public static InvalidAppointmentError missingId() {
    return new InvalidAppointmentError(Reason.MISSING_ID, "You need to provide an ID to update.");
  }
}
