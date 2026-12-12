package com.gobarber.domain.shared.errors;

import com.gobarber.domain.shared.AppError;

public class UserRepositoryError extends AppError {
  public enum Reason {
    ALREADY_EXISTS, NOT_FOUND
  }

  private UserRepositoryError(Reason reason, String message, int status) {
    super(reason, message, status);
  }

  public static UserRepositoryError alreadyExists(String email) {
    return new UserRepositoryError(Reason.ALREADY_EXISTS, "User with email \"" + email + "\" already exists.", 406);
  }

  public static UserRepositoryError notFound(String id) {
    return new UserRepositoryError(Reason.NOT_FOUND, "User with ID: \"" + id + "\" does not exist.", 404);
  }
}
