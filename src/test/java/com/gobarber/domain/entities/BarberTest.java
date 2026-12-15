package com.gobarber.domain.entities;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;

import com.gobarber.domain.shared.errors.InvalidNameError;
import com.gobarber.domain.shared.errors.InvalidBarberError;

class BarberTest {
  private final Barber.Factory barberFactory = new Barber.Factory();
  private final String name = "John Barber";
  private final String location = "Somewhere Over the Rainbow";
  private final String description = "I am a barber with a piano";
  private final Boolean openAtNight = true;
  private final Boolean openOnWeekends = true;
  private final String userId = "user-123-456";
  private final String newName = "Jane Doe";
  private final String newLocation = "Somewhere Over the Clouds";
  private final String newDescription = "I am a barber with a guitar";

  private Either<AppError, Barber> response;
  private Barber currentResponse;

  @BeforeEach
  void setUp() {
    response = barberFactory
        .create(new Barber.CreateProps(name, location, description, openAtNight, openOnWeekends, userId));
    currentResponse = ((Either.Right<AppError, Barber>) response).value();
  }
  // Create Barber Tests
  @Test
  void mustReturnInvalidNameErrorWhenBarberNameIsInvalid() {
    var response = barberFactory
        .create(new Barber.CreateProps("Jo", location, description, openAtNight, openOnWeekends, userId));

    assertTrue(response.isLeft());

    if (response instanceof Either.Left<AppError, Barber> left) {
      assertInstanceOf(InvalidNameError.class, left.value());
    }
  }

  @Test
  void mustCreateABarberWithValidData() {
    assertTrue(response.isRight());
    assertNotNull(currentResponse.getId());
    assertEquals(name, currentResponse.name.value);
    assertEquals(location, currentResponse.location);
    assertEquals(description, currentResponse.description);
    assertEquals(openAtNight, currentResponse.openAtNight);
    assertEquals(openOnWeekends, currentResponse.openOnWeekends);
    assertEquals(userId, currentResponse.userId);
  }

  @Test
  void mustCreateABarberThatDoesNotOpenAtNightNorOnWeekends() {
    var createResponse = barberFactory
        .create(new Barber.CreateProps(name, location, description, false, false, userId));

    assertTrue(createResponse.isRight());

    Barber barber = ((Either.Right<AppError, Barber>) createResponse).value();

    assertFalse(barber.openAtNight);
    assertFalse(barber.openOnWeekends);
  }
  // Shouldn't Update Barber Tests
  @Test
  void mustNotUpdateBarberWhenCurrentBarberIsNull() {
    var updatedProps = Barber.UpdateProps.builder().name(newName).build();

    var updatedResponse = barberFactory.update(null, updatedProps);

    assertTrue(updatedResponse.isLeft());

    if (updatedResponse instanceof Either.Left<AppError, Barber> left) {
      assertInstanceOf(InvalidBarberError.class, left.value());
      assertEquals(InvalidBarberError.Reason.MISSING_ID, left.value().reason);
      assertEquals(InvalidBarberError.missingId().getMessage(), left.value().getMessage());
    }
  }

  @Test
  void mustNotUpdateWhenBuilderIsEmpty() {
    var emptyProps = Barber.UpdateProps.builder().build();

    var updatedResponse = barberFactory.update(currentResponse, emptyProps);

    assertTrue(updatedResponse.isLeft());

    if (updatedResponse instanceof Either.Left<AppError, Barber> left) {
      assertInstanceOf(InvalidBarberError.class, left.value());
      assertEquals(InvalidBarberError.Reason.EMPTY_PROPS, left.value().reason);
      assertEquals(InvalidBarberError.emptyProps().getMessage(), left.value().getMessage());
    }
  }

  @Test
  void mustNotUpdateWhenPropsAreNull() {
    var updatedResponse = barberFactory.update(currentResponse, null);

    assertTrue(updatedResponse.isLeft());

    if (updatedResponse instanceof Either.Left<AppError, Barber> left) {
      assertInstanceOf(InvalidBarberError.class, left.value());
      assertEquals(InvalidBarberError.Reason.EMPTY_PROPS, left.value().reason);
    }
  }

  @Test
  void mustNotUpdateBarberWhenDataIsInvalid() {
    var updatedResponse = barberFactory.update(currentResponse,
        new Barber.UpdateProps("Ja", newLocation, newDescription, false, false));

    assertTrue(updatedResponse.isLeft());

    if (updatedResponse instanceof Either.Left<AppError, Barber> left) {
      assertInstanceOf(InvalidNameError.class, left.value());
    }
  }
  // Should Update Barber Tests
  @Test
  void mustUpdateOnlyLocationAndDescriptionUsingBuilder() {
    var updatedProps = Barber.UpdateProps.builder().location(newLocation).description(newDescription).build();

    var updatedResponse = barberFactory.update(currentResponse, updatedProps);

    assertTrue(updatedResponse.isRight());

    Barber updatedBarber = ((Either.Right<AppError, Barber>) updatedResponse).value();

    assertNotNull(updatedBarber.getId());
    assertEquals(currentResponse.getId(), updatedBarber.getId());
    assertNotEquals(currentResponse.location, updatedBarber.location);
    assertNotEquals(currentResponse.description, updatedBarber.description);
    assertEquals(name, updatedBarber.name.value); // Unchanged data
    assertEquals(openAtNight, updatedBarber.openAtNight);
    assertEquals(openOnWeekends, updatedBarber.openOnWeekends);
    assertEquals(userId, updatedBarber.userId);
    assertEquals(newLocation, updatedBarber.location); // New data
    assertEquals(newDescription, updatedBarber.description);
  }

  @Test
  void mustUpdateBarberWhenDataIsValid() {
    var updatedResponse = barberFactory.update(currentResponse,
        new Barber.UpdateProps(newName, newLocation, newDescription, false, false));

    assertTrue(updatedResponse.isRight());

    Barber updatedBarber = ((Either.Right<AppError, Barber>) updatedResponse).value();

    assertNotNull(updatedBarber.getId());
    assertEquals(currentResponse.getId(), updatedBarber.getId());
    assertNotEquals(currentResponse.name.value, updatedBarber.name.value);
    assertNotEquals(currentResponse.location, updatedBarber.location);
    assertNotEquals(currentResponse.description, updatedBarber.description);
    assertEquals(newName, updatedBarber.name.value);
    assertEquals(newLocation, updatedBarber.location);
    assertEquals(newDescription, updatedBarber.description);
    assertFalse(updatedBarber.openAtNight);
    assertFalse(updatedBarber.openOnWeekends);
    assertEquals(userId, updatedBarber.userId); // Immutable data
  }

  @Test
  void mustUpdateOnlyOpenAtNightWhenItIsFalse() {
    var updatedProps = Barber.UpdateProps.builder().openAtNight(false).build();

    var updatedResponse = barberFactory.update(currentResponse, updatedProps);

    assertTrue(updatedResponse.isRight());

    Barber updatedBarber = ((Either.Right<AppError, Barber>) updatedResponse).value();

    assertFalse(updatedBarber.openAtNight);
  }

  @Test
  void mustKeepOpenOnWeekendsWhenOnlyOpenAtNightIsUpdated() {
    var updatedProps = Barber.UpdateProps.builder().openAtNight(false).build();

    var updatedResponse = barberFactory.update(currentResponse, updatedProps);

    assertTrue(updatedResponse.isRight());

    Barber updatedBarber = ((Either.Right<AppError, Barber>) updatedResponse).value();

    assertFalse(updatedBarber.openAtNight);
    assertTrue(updatedBarber.openOnWeekends);
    assertEquals(name, updatedBarber.name.value);
    assertEquals(location, updatedBarber.location);
    assertEquals(description, updatedBarber.description);
  }

  @Test
  void mustKeepUserIdWhenBarberIsUpdated() {
    var updatedProps = Barber.UpdateProps.builder().name(newName).build();

    var updatedResponse = barberFactory.update(currentResponse, updatedProps);

    assertTrue(updatedResponse.isRight());

    Barber updatedBarber = ((Either.Right<AppError, Barber>) updatedResponse).value();

    assertEquals(userId, updatedBarber.userId);
    assertEquals(newName, updatedBarber.name.value);
  }

  @Test
  void mustNotChangeTheCurrentBarberWhenUpdating() {
    var updatedProps = Barber.UpdateProps.builder().name(newName).location(newLocation).openAtNight(false).build();

    var updatedResponse = barberFactory.update(currentResponse, updatedProps);

    assertTrue(updatedResponse.isRight());

    Barber updatedBarber = ((Either.Right<AppError, Barber>) updatedResponse).value();

    assertNotSame(currentResponse, updatedBarber);
    assertEquals(name, currentResponse.name.value);
    assertEquals(location, currentResponse.location);
    assertTrue(currentResponse.openAtNight);
  }

}
