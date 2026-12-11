package com.gobarber.domain.shared.errors;

import com.gobarber.domain.shared.AppError;

public class InvalidNameError extends AppError {
  public enum Reason {
    EMPTY_OR_BLANK, TOO_SHORT, TOO_LONG
  }

  public InvalidNameError(Reason reason, String message) {
    super(reason, message);
  }

  public static InvalidNameError empty() {
    return new InvalidNameError(Reason.EMPTY_OR_BLANK, "Name cannot be empty or blank.");
  }

  public static InvalidNameError tooShort(String name, int minLength) {
    return new InvalidNameError(Reason.TOO_SHORT,
        "Invalid name: \"" + name + "\". Minimum length is " + minLength + " characters.");
  }

  public static InvalidNameError tooLong(int maxLength) {
    return new InvalidNameError(Reason.TOO_LONG, "Invalid name. Maximum length is " + maxLength + " characters.");
  }
}
