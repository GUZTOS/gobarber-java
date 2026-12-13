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
}
