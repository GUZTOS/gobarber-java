package com.gobarber.domain.services.users;

import java.time.Instant;

import com.gobarber.domain.interfaces.IUserRepository;

import com.gobarber.domain.entities.User;

import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;

import com.gobarber.domain.usecases.UsersUsecase;

import com.gobarber.core.adapters.models.IHashAdapter;
import com.gobarber.core.adapters.models.ITokenAdapter;

public class CreateUserService {
  public record Request(String name, String email, String password, String location, String avatar) {
    public Request(String name, String email, String password, String location) {
      this(name, email, password, location, null);
    }
  }

  public record Response(UserOutput user, String token) {}

  public record UserOutput(String id, String name, String email, String location, String avatar, Instant createdAt,
      Instant updatedAt) {}

  private final IUserRepository usersRepository;
  private final UsersUsecase usersUsecase;
  private final IHashAdapter hashAdapter;
  private final ITokenAdapter tokenAdapter;
  private final User.Factory userFactory;

  public CreateUserService(IUserRepository usersRepository, UsersUsecase usersUsecase, IHashAdapter hashAdapter,
      ITokenAdapter tokenAdapter) {
    this.usersRepository = usersRepository;
    this.usersUsecase = usersUsecase;
    this.hashAdapter = hashAdapter;
    this.tokenAdapter = tokenAdapter;
    this.userFactory = new User.Factory();
  }

  public Either<AppError, Response> handle(Request request) {
    this.usersUsecase.checkUserAlreadyExists(request.email());

    var userOrError = this.userFactory.create(new User.CreateProps(request.name(), request.email(), request.password(),
        request.location(), request.avatar()));

    if (userOrError instanceof Either.Left<AppError, User> left) {
      return Either.left(left.value());
    }

    User validUser = ((Either.Right<AppError, User>) userOrError).value();

    validUser.password = this.hashAdapter.generateHash(request.password());

    User savedUser = this.usersRepository.save(validUser);

    String token = this.tokenAdapter.createToken(savedUser.getId());

    var userOutput = new UserOutput(savedUser.getId(), savedUser.name.value, savedUser.email, savedUser.location,
        savedUser.avatar, savedUser.getCreatedAt(), savedUser.getUpdatedAt());

    return Either.right(new Response(userOutput, token));
  }
}
