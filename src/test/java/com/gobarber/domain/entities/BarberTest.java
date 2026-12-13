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
  private final String name = "John Doe";
  private final String email = "john@doe.com";
  private final String password = "johndoe";
  private final String location = "Somewhere Over the Rainbow";
  private final String avatar = "avatar.png";
  private final String newName = "Jane Doe";
  private final String newPassword = "janedoe";
  private final String newLocation = "Somewhere Over the Clouds";

  private Either<AppError, Barber> response;
  private Barber currentResponse;

  @BeforeEach
  void setUp() {
    response = barberFactory.create(new Barber.CreateProps(name, email, password, location, avatar));
    currentResponse = ((Either.Right<AppError, Barber>) response).value();
  }

  @Test
  void mustReturnInvalidNameErrorWhenBarberNameIsInvalid() {
    var response = barberFactory.create(new Barber.CreateProps("Jo", email, password, location, avatar));

    assertTrue(response.isLeft());

    if (response instanceof Either.Left<AppError, Barber> left) {
      assertInstanceOf(InvalidNameError.class, left.value());
    }
  }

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
  void mustNotUpdateBarberWhenBuilderIsEmpty() {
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
  void mustNotUpdateBarberWhenDataIsInvalid() {
    var updatedResponse = barberFactory.update(currentResponse, new Barber.UpdateProps("Ja", newPassword, newLocation));

    assertTrue(updatedResponse.isLeft());

    if (updatedResponse instanceof Either.Left<AppError, Barber> left) {
      assertInstanceOf(InvalidNameError.class, left.value());
    }
  }

  @Test
  void mustCreateAnBarberWithValidData() {
    assertTrue(response.isRight());
    assertNotNull(currentResponse.getId());
    assertEquals(name, currentResponse.name.value);
    assertEquals(email, currentResponse.email);
    assertEquals(password, currentResponse.password);
    assertEquals(location, currentResponse.location);
    assertEquals(avatar, currentResponse.avatar);
  }

  @Test
  void mustUpdateOnlyBarberPasswordAndLocationUsingBuilder() {
    var updatedProps = Barber.UpdateProps.builder().password(newPassword).location(newLocation).build();

    var updatedResponse = barberFactory.update(currentResponse, updatedProps);

    assertTrue(updatedResponse.isRight());

    Barber updatedBarber = ((Either.Right<AppError, Barber>) updatedResponse).value();

    assertNotNull(updatedBarber.getId());
    assertEquals(currentResponse.getId(), updatedBarber.getId());
    assertNotEquals(currentResponse.password, updatedBarber.password);
    assertNotEquals(currentResponse.location, updatedBarber.location);
    assertEquals(name, updatedBarber.name.value);
    assertEquals(email, updatedBarber.email);
    assertEquals(newPassword, updatedBarber.password);
    assertEquals(newLocation, updatedBarber.location);
  }

  @Test
  void mustUpdateBarberWhenDataIsValid() {
    var updatedResponse = barberFactory.update(currentResponse,
        new Barber.UpdateProps(newName, newPassword, newLocation));

    assertTrue(updatedResponse.isRight());

    Barber updatedBarber = ((Either.Right<AppError, Barber>) updatedResponse).value();

    assertNotNull(updatedBarber.getId());
    assertEquals(currentResponse.getId(), updatedBarber.getId());
    assertNotEquals(currentResponse.name.value, updatedBarber.name.value);
    assertNotEquals(currentResponse.password, updatedBarber.password);
    assertNotEquals(currentResponse.location, updatedBarber.location);
    assertEquals(newName, updatedBarber.name.value);
    assertEquals(email, updatedBarber.email);
    assertEquals(newPassword, updatedBarber.password);
    assertEquals(newLocation, updatedBarber.location);
  }
}
