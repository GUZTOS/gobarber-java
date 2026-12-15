package com.gobarber.domain.entities;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;

import com.gobarber.domain.shared.errors.InvalidAppointmentError;
import com.gobarber.domain.shared.errors.InvalidSolicitedDateError;

class AppointmentsTest {
  private final Appointments.Factory appointmentsFactory = new Appointments.Factory();

  private final String barberId = "barber-123-456";
  private final String userId = "user-123-456";
  private final Instant createdAt = Instant.parse("2024-06-01T14:30:00Z");
  private final Instant updatedAt = Instant.parse("2024-06-02T14:30:00Z");
  private final Instant solicitedDate = Instant.parse("2024-06-03T14:30:00Z");

  private final Instant newSolicitedDate = Instant.parse("2024-06-10T09:00:00Z");

  private final Instant invalidSolicitedDate = Instant.parse("2024-05-01T14:30:00Z");

  private Either<AppError, Appointments> response;
  private Appointments currentResponse;

  @BeforeEach
  void setUp() {
    response = appointmentsFactory
        .create(new Appointments.CreateProps(barberId, userId, solicitedDate, createdAt, updatedAt));
    currentResponse = ((Either.Right<AppError, Appointments>) response).value();
  }

  @Test
  void mustNotCreateAnAppointmentWithInvalidSolicitedDate() {
    var createResponse = appointmentsFactory
        .create(new Appointments.CreateProps(barberId, userId, invalidSolicitedDate, createdAt, updatedAt));

    assertTrue(createResponse.isLeft());

    if (createResponse instanceof Either.Left<AppError, Appointments> left) {
      assertInstanceOf(InvalidSolicitedDateError.class, left.value());
      assertEquals(InvalidSolicitedDateError.Reason.BEFORE_CREATION_DATE, left.value().reason);
      assertEquals(InvalidSolicitedDateError.beforeCreationDate().getMessage(), left.value().getMessage());
    }
  }

  @Test
  void mustCreateAnAppointmentWhenSolicitedDateIsEqualToCreatedAt() {
    var createResponse = appointmentsFactory
        .create(new Appointments.CreateProps(barberId, userId, createdAt, createdAt, updatedAt));

    assertTrue(createResponse.isRight());
  }

  @Test
  void mustCreateAnAppointmentWithValidData() {
    assertTrue(response.isRight());
    assertNotNull(currentResponse.getId());
    assertEquals(barberId, currentResponse.barberId);
    assertEquals(userId, currentResponse.userId);
    assertEquals(solicitedDate, currentResponse.solicitedDate);
    assertEquals(createdAt, currentResponse.getCreatedAt());
    assertEquals(updatedAt, currentResponse.getUpdatedAt());
  }

  @Test
  void mustNotUpdateAppointmentWhenCurrentAppointmentIsNull() {
    var updatedProps = Appointments.UpdateProps.builder().solicitedDate(newSolicitedDate).build();

    var updatedResponse = appointmentsFactory.update(null, updatedProps);

    assertTrue(updatedResponse.isLeft());

    if (updatedResponse instanceof Either.Left<AppError, Appointments> left) {
      assertInstanceOf(InvalidAppointmentError.class, left.value());
      assertEquals(InvalidAppointmentError.Reason.MISSING_ID, left.value().reason);
      assertEquals(InvalidAppointmentError.missingId().getMessage(), left.value().getMessage());
    }
  }

  @Test
  void mustNotUpdateWhenBuilderIsEmpty() {
    var emptyProps = Appointments.UpdateProps.builder().build();

    var updatedResponse = appointmentsFactory.update(currentResponse, emptyProps);

    assertTrue(updatedResponse.isLeft());

    if (updatedResponse instanceof Either.Left<AppError, Appointments> left) {
      assertInstanceOf(InvalidAppointmentError.class, left.value());
      assertEquals(InvalidAppointmentError.Reason.EMPTY_PROPS, left.value().reason);
      assertEquals(InvalidAppointmentError.emptyProps().getMessage(), left.value().getMessage());
    }
  }
  @Test
  void mustNotUpdateWhenPropsAreNull() {
    var updatedResponse = appointmentsFactory.update(currentResponse, null);

    assertTrue(updatedResponse.isLeft());

    if (updatedResponse instanceof Either.Left<AppError, Appointments> left) {
      assertInstanceOf(InvalidAppointmentError.class, left.value());
      assertEquals(InvalidAppointmentError.Reason.EMPTY_PROPS, left.value().reason);
    }
  }

  @Test
  void mustNotUpdateAppointmentWhenSolicitedDateIsInvalid() {
    var updatedProps = Appointments.UpdateProps.builder().solicitedDate(invalidSolicitedDate).build();

    var updatedResponse = appointmentsFactory.update(currentResponse, updatedProps);

    assertTrue(updatedResponse.isLeft());

    if (updatedResponse instanceof Either.Left<AppError, Appointments> left) {
      assertInstanceOf(InvalidSolicitedDateError.class, left.value());
      assertEquals(InvalidSolicitedDateError.Reason.BEFORE_CREATION_DATE, left.value().reason);
      assertEquals(InvalidSolicitedDateError.beforeCreationDate().getMessage(), left.value().getMessage());
    }
  }

  @Test
  void mustRescheduleAnAppointmentWhenSolicitedDateIsValid() {
    var updatedProps = Appointments.UpdateProps.builder().solicitedDate(newSolicitedDate).build();

    var updatedResponse = appointmentsFactory.update(currentResponse, updatedProps);

    assertTrue(updatedResponse.isRight());

    Appointments updatedAppointment = ((Either.Right<AppError, Appointments>) updatedResponse).value();

    assertNotNull(updatedAppointment.getId());
    assertEquals(currentResponse.getId(), updatedAppointment.getId());
    assertNotEquals(currentResponse.solicitedDate, updatedAppointment.solicitedDate);
    assertEquals(newSolicitedDate, updatedAppointment.solicitedDate); // New data
    assertEquals(barberId, updatedAppointment.barberId); // Immutable data
    assertEquals(userId, updatedAppointment.userId);
  }

  @Test
  void mustKeepCreatedAtWhenAppointmentIsUpdated() {
    var updatedProps = Appointments.UpdateProps.builder().solicitedDate(newSolicitedDate).build();

    var updatedResponse = appointmentsFactory.update(currentResponse, updatedProps);

    assertTrue(updatedResponse.isRight());

    Appointments updatedAppointment = ((Either.Right<AppError, Appointments>) updatedResponse).value();

    assertEquals(createdAt, updatedAppointment.getCreatedAt());
  }

  @Test
  void mustNotChangeTheCurrentAppointmentWhenUpdating() {
    var updatedProps = Appointments.UpdateProps.builder().solicitedDate(newSolicitedDate).build();

    var updatedResponse = appointmentsFactory.update(currentResponse, updatedProps);

    assertTrue(updatedResponse.isRight());

    Appointments updatedAppointment = ((Either.Right<AppError, Appointments>) updatedResponse).value();

    assertNotSame(currentResponse, updatedAppointment);
    assertEquals(solicitedDate, currentResponse.solicitedDate);
  }

}
