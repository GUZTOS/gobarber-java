package com.gobarber.domain.entities;

import com.gobarber.domain.bases.Entity;
import com.gobarber.domain.interfaces.EntityFactory;

import com.gobarber.domain.entities.interfaces.BarberProps;

import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;

import com.gobarber.domain.shared.errors.InvalidBarberError;
import com.gobarber.domain.shared.errors.InvalidNameError;
import com.gobarber.domain.entities.modules.Name;

public class Barber extends Entity<BarberProps> {
  public record CreateProps(String name, String email, String password, String location, String avatar) {}

  public record UpdateProps(String name, String password, String location) {
    public boolean isEmpty() {
      return (name == null || name.isBlank()) && (password == null || password.isBlank())
          && (location == null || location.isBlank());
    }

    public static Builder builder() {
      return new Builder();
    }

    public static class Builder {
      private String name;
      private String password;
      private String location;

      public Builder name(String name) {
        this.name = name;
        return this;
      }

      public Builder password(String password) {
        this.password = password;
        return this;
      }

      public Builder location(String location) {
        this.location = location;
        return this;
      }

      public UpdateProps build() {
        return new UpdateProps(name, password, location);
      }
    }
  }

  private static final Name.Factory nameFactory = new Name.Factory();

  public Name name;
  public String email;
  public String password;
  public String location;
  public String avatar;

  private Barber(String id, BarberProps props) {
    super(id, props);

    this.name = props.name();
    this.email = props.email();
    this.password = props.password();
    this.location = props.location();
    this.avatar = props.avatar();
  }

  public static class Factory implements EntityFactory<Barber, CreateProps, UpdateProps> {
    @Override
    public Either<AppError, Barber> create(CreateProps props) {
      var nameOrError = nameFactory.create(props.name());

      if (nameOrError instanceof Either.Left<InvalidNameError, Name> left) {
        return Either.left(left.value());
      }

      Name validName = ((Either.Right<InvalidNameError, Name>) nameOrError).value();

      var validatedProps = new BarberProps(validName, props.email(), props.password(), props.location(),
          props.avatar());

      return Either.right(new Barber(null, validatedProps));
    }

    @Override
    public Either<AppError, Barber> update(Barber currentBarber, UpdateProps props) {
      if (currentBarber == null || currentBarber.getId() == null || currentBarber.getId().isBlank()) {
        return Either.left(InvalidBarberError.missingId());
      }

      Name updatedName = currentBarber.name;

      if (props == null || props.isEmpty()) {
        return Either.left(InvalidBarberError.emptyProps());
      }

      if (props.name() != null) {
        var nameOrError = nameFactory.create(props.name());

        if (nameOrError instanceof Either.Left<InvalidNameError, Name> left) {
          return Either.left(left.value());
        }
        updatedName = ((Either.Right<InvalidNameError, Name>) nameOrError).value();
      }

      String updatedPassword = (props.password() != null) ? props.password() : currentBarber.password;
      String updatedLocation = (props.location() != null) ? props.location() : currentBarber.location;

      var validatedProps = new BarberProps(updatedName, currentBarber.email, updatedPassword, updatedLocation,
          currentBarber.avatar);

      return Either.right(new Barber(currentBarber.getId(), validatedProps));
    }
  }
}
