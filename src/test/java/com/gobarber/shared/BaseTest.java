package com.gobarber.shared;

import com.gobarber.domain.entities.User;

public abstract class BaseTest<S> {
  protected S sut;

  protected final User.Factory userFactory = new User.Factory();

  protected final String name = "John Doe";
  protected final String email = "john@doe.com";
  protected final String password = "johndoe";
  protected final String location = "Somewhere Over the Rainbow";
  protected final String newName = "Jane Doe";
  protected final String newPassword = "janedoe";
  protected final String newLocation = "Somewhere Over the Clouds";
  protected final String invalidName = "Jo";
  protected final String barberName = "John Barber";
  protected final String barberLocation = "Somewhere Over the Rainbow";
  protected final String description = "I am a barber with a piano";
  protected final Boolean openAtNight = true;
  protected final Boolean openOnWeekends = true;
  protected final String userId = "user-123-456";
  protected final String newBarberName = "Jane Doe";
  protected final String newBarberLocation = "Somewhere Over the Clouds";
  protected final String newDescription = "I am a barber with a guitar";
}
