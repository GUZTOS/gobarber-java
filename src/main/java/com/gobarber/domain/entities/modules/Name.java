package com.gobarber.domain.entities.modules;

import static com.gobarber.shared.constants.DomainConstants.NAME_MAX_LENGTH;
import static com.gobarber.shared.constants.DomainConstants.NAME_MIN_LENGTH;

import com.gobarber.domain.bases.ValueObject;
import com.gobarber.domain.interfaces.ValueObjectFactory;

import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.InvalidNameError;

public class Name extends ValueObject<String> {
  private Name(String name) {
    super(name);
  }

  public static class Factory implements ValueObjectFactory<Name, String> {
    @Override
    public Either<InvalidNameError, Name> create(String name) {
      // Checks if the name is empty or blank, if it is then throws an error
      if (name == null || name.isBlank()) {
        return Either.left(InvalidNameError.empty());
      }

      String trimmed = name.trim();

      // Checks if the name hits the minimum length, if not then throws an error
      if (trimmed.length() < NAME_MIN_LENGTH) {
        return Either.left(InvalidNameError.tooShort(trimmed, NAME_MIN_LENGTH));
      }

      // Checks if the name hits the maximum length, if it does then throws an error
      if (trimmed.length() > NAME_MAX_LENGTH) {
        return Either.left(InvalidNameError.tooLong(NAME_MAX_LENGTH));
      }

      // If everythig's alright, creates new name
      return Either.right(new Name(trimmed));
    }
  }
}
