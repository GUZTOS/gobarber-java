package com.gobarber.domain.shared.errors;

import com.gobarber.domain.shared.AppError;

public class InvalidSolicitedDateError extends AppError {
  public enum Reason {
    BEFORE_CREATION_DATE
  }

  public InvalidSolicitedDateError(Reason reason, String message) {
    super(reason, message);
  }

  public static InvalidSolicitedDateError beforeCreationDate() {
    return new InvalidSolicitedDateError(Reason.BEFORE_CREATION_DATE,
        "The solicited date can not be before the appointment creation date.");
  }
}
