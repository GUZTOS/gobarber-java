package com.gobarber.domain.entities.modules;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import static com.gobarber.shared.constants.DomainConstants.NAME_MAX_LENGTH;
import static com.gobarber.shared.constants.DomainConstants.NAME_MIN_LENGTH;

import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.InvalidNameError;

class NameTest {
  private static final Name.Factory nameFactory = new Name.Factory();

  // The name can not be empty or blank then it must return a EMPTY_OR_BLANK error
  @Test
  void shouldNotBeAbleToCreateANewNameWithBlankName() {
    String invalidName = "";

    var response = nameFactory.create(invalidName);

    assertTrue(response.isLeft());

    if (response instanceof Either.Left<InvalidNameError, Name> left) {
      assertEquals(InvalidNameError.Reason.EMPTY_OR_BLANK, left.value().reason);
      assertEquals(InvalidNameError.empty().getMessage(), left.value().getMessage());
    }
  }

  // If the name does not hit the minimum length then it must return a TOO_SHORT
  // error
  @Test
  void shouldFailWhenNameIsTooShort() {
    String invalidName = "Jo";

    var response = nameFactory.create(invalidName);

    assertTrue(response.isLeft());

    if (response instanceof Either.Left<InvalidNameError, Name> left) {
      assertEquals(InvalidNameError.Reason.TOO_SHORT, left.value().reason);
      assertEquals(InvalidNameError.tooShort(invalidName, NAME_MIN_LENGTH).getMessage(), left.value().getMessage());
    }
  }

  // If the name hits the maximum length then it must return a TOO_LONG error
  @Test
  void shouldFailWhenNameIsTooLong() {
    var response = nameFactory.create("a".repeat(NAME_MAX_LENGTH + 1));

    assertTrue(response.isLeft());

    if (response instanceof Either.Left<InvalidNameError, Name> left) {
      assertEquals(InvalidNameError.Reason.TOO_LONG, left.value().reason);
      assertEquals(InvalidNameError.tooLong(NAME_MAX_LENGTH).getMessage(), left.value().getMessage());
    }
  }

  // Must create a name if it hits correctly all the rules
  @Test
  void shouldBeAbleToCreateANewName() {
    String name = "John Doe";

    var response = nameFactory.create(name);

    assertTrue(response.isRight());

    if (response instanceof Either.Right<InvalidNameError, Name> right) {
      assertEquals(name, right.value().value);
    }
  }
}
