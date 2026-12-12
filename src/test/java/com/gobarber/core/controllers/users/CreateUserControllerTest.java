package com.gobarber.core.controllers.users;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import com.gobarber.domain.services.users.CreateUserService;
import com.gobarber.inmemory.InMemoryUserRepository;
import com.gobarber.domain.usecases.UsersUsecase;

import com.gobarber.core.adapters.implementations.HashAdapter;
import com.gobarber.core.adapters.implementations.TokenAdapter;

import com.gobarber.app.ports.HttpRequest;

class CreateUserControllerTest {
  private final String name = "John Doe";
  private final String email = "john@doe.com";
  private final String password = "johndoe";
  private final String location = "Somewhere Over the Rainbow";
  private CreateUserController sut;

  @BeforeEach
  void setUp() {
    var usersRepository = new InMemoryUserRepository();
    var usersUsecase = new UsersUsecase(usersRepository);
    var hashAdapter = new HashAdapter(1000);
    var tokenAdapter = new TokenAdapter();
    var createUserService = new CreateUserService(usersRepository, usersUsecase, hashAdapter, tokenAdapter);

    sut = new CreateUserController(createUserService);
  }

  @Test
  void shouldBeAbleToReturn201AndUserResponseWhenRequestIsValid() {
    var request = new HttpRequest(Map.of("name", name, "email", email, "password", password, "location", location));

    var response = sut.execute(request);

    assertEquals(201, response.statusCode());
    assertInstanceOf(CreateUserService.Response.class, response.body());

    var data = (CreateUserService.Response) response.body();

    assertEquals(name, data.output().name());
    assertEquals(email, data.output().email());
    assertEquals(location, data.output().location());
    assertNotNull(data.token());
  }

  @Test
  void shouldReturn406WhenNameIsInvalid() {
    var request = new HttpRequest(Map.of("name", "Jo", "email", email, "password", password, "location", location));

    var response = sut.execute(request);

    assertEquals(406, response.statusCode());
  }

  @Test
  void shouldReturn406WhenEmailAlreadyExists() {
    var request = new HttpRequest(Map.of("name", name, "email", email, "password", password, "location", location));  

    sut.execute(request);

    var response = sut.execute(request);

    assertEquals(406, response.statusCode());
  }
}
