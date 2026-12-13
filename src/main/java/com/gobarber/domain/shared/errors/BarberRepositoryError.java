package com.gobarber.domain.shared.errors;

import com.gobarber.domain.shared.AppError;

/**
 * Domain error thrown when barber repository constraints fail.
 */
public class BarberRepositoryError extends AppError {
  public enum Reason {
    ALREADY_EXISTS, NOT_FOUND
  }

  private BarberRepositoryError(Reason reason, String message, int status) {
    super(reason, message, status);
  }

  public static BarberRepositoryError alreadyExists(String email) {
    return new BarberRepositoryError(Reason.ALREADY_EXISTS, "Barber with email \"" + email + "\" already exists.", 406);
  }

  public static BarberRepositoryError notFound(String id) {
    return new BarberRepositoryError(Reason.NOT_FOUND, "Barber with ID: \"" + id + "\" does not exist.", 404);
  }
}