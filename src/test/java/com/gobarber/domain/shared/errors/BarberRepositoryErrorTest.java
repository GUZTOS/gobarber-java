package com.gobarber.domain.shared.errors;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class BarberRepositoryErrorTest {
  @Test
  void shouldCreateAlreadyExistsErrorWithEmail() {
    var error = BarberRepositoryError.alreadyExists("barber@doe.com");

    assertEquals(BarberRepositoryError.Reason.ALREADY_EXISTS, error.reason);
    assertEquals("Barber with email \"barber@doe.com\" already exists.", error.getMessage());
  }

  @Test
  void shouldCreateNotFoundErrorWithId() {
    var error = BarberRepositoryError.notFound("barber-123");

    assertEquals(BarberRepositoryError.Reason.NOT_FOUND, error.reason);
    assertEquals("Barber with ID: \"barber-123\" does not exist.", error.getMessage());
  }
}