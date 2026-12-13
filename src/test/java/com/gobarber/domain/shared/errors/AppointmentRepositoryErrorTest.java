package com.gobarber.domain.shared.errors;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class AppointmentRepositoryErrorTest {
  @Test
  void shouldCreateAlreadyBookedErrorWithDate() {
    var error = AppointmentRepositoryError.alreadyBooked("2026-12-14T10:00:00Z");

    assertEquals(AppointmentRepositoryError.Reason.ALREADY_BOOKED, error.reason);
    assertEquals("Appointment at \"2026-12-14T10:00:00Z\" is already booked.", error.getMessage());
  }

  @Test
  void shouldCreateNotFoundErrorWithId() {
    var error = AppointmentRepositoryError.notFound("appointment-123");

    assertEquals(AppointmentRepositoryError.Reason.NOT_FOUND, error.reason);
    assertEquals("Appointment with ID: \"appointment-123\" does not exist.", error.getMessage());
  }
  @Test
void shouldCreateBarberAlreadyBookedError() {
  var error = AppointmentRepositoryError.barberAlreadyBooked("barber-123", "2026-12-14T10:00:00Z");

  assertEquals(AppointmentRepositoryError.Reason.ALREADY_BOOKED, error.reason);
  assertEquals("Barber \"barber-123\" already has an appointment at \"2026-12-14T10:00:00Z\".",
      error.getMessage());
  }
}