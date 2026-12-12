package com.gobarber.domain.services.users;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.inmemory.InMemoryUserRepository;

import com.gobarber.domain.usecases.UsersUsecase;
import com.gobarber.core.adapters.implementations.TokenAdapter;
import com.gobarber.core.adapters.implementations.HashAdapter;

import static com.gobarber.shared.constants.CoreConstants.DEFAULT_HASH_ITERATIONS;

import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;

import com.gobarber.domain.shared.errors.InvalidNameError;
import com.gobarber.domain.shared.errors.UserRepositoryError;

class CreateUserServiceTest {
  private record SutOutput(CreateUserService sut, InMemoryUserRepository usersRepository, HashAdapter hashAdapter,
      TokenAdapter tokenAdapter) {}

  private final String name = "John Doe";
  private final String email = "john@doe.com";
  private final String password = "johndoe";
  private final String location = "Somewhere Over the Rainbow";

  private SutOutput makeSut() {
    var usersRepository = new InMemoryUserRepository();
    var usersUsecase = new UsersUsecase(usersRepository);
    var hashAdapter = new HashAdapter(DEFAULT_HASH_ITERATIONS);
    var tokenAdapter = new TokenAdapter();

    var sut = new CreateUserService(usersRepository, usersUsecase, hashAdapter, tokenAdapter);

    return new SutOutput(sut, usersRepository, hashAdapter, tokenAdapter);
  }

  private SutOutput env;

  @BeforeEach
  void setUp() {
    env = makeSut();
  }

  @Test
  void shouldBeAbleToCreateANewUser() {
    var response = env.sut().handle(new CreateUserService.Request(name, email, password, location));

    assertTrue(response.isRight());

    var data = ((Either.Right<AppError, CreateUserService.Response>) response).value();

    assertNotNull(data);
    assertEquals(name, data.output().name());
    assertEquals(email, data.output().email());

    var savedUser = env.usersRepository().items.get(0);

    assertNotEquals(password, savedUser.password);
    assertTrue(env.hashAdapter().compareHash(password, savedUser.password));

    var verifiedUserId = env.tokenAdapter().verifyToken(data.token());

    assertTrue(verifiedUserId.isPresent());
    assertEquals(data.output().id(), verifiedUserId.get());
  }

  @Test
  void shouldNotCreateUserWhenEmailAlreadyExists() {
    var response = new CreateUserService.Request(name, email, password, location);

    env.sut().handle(response);

    var error = assertThrows(UserRepositoryError.class, () -> {
      env.sut().handle(response);
    });

    assertEquals(UserRepositoryError.Reason.ALREADY_EXISTS, error.reason);
    assertEquals(UserRepositoryError.alreadyExists(email).getMessage(), error.getMessage());
  }

  @Test
  void shouldReturnLeftWhenUserDataIsInvalid() {
    var response = env.sut().handle(new CreateUserService.Request("Jo", email, password, location));

    assertTrue(response.isLeft());
    assertTrue(env.usersRepository().items.isEmpty());

    if (response instanceof Either.Left<AppError, CreateUserService.Response> left) {
      assertInstanceOf(InvalidNameError.class, left.value());
    }
  }
}
