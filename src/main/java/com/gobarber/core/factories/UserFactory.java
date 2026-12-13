package com.gobarber.core.factories;

import com.gobarber.core.controllers.users.CreateUserController;
import com.gobarber.domain.services.users.CreateUserService;

import com.gobarber.domain.interfaces.IUserRepository;

import com.gobarber.core.adapters.implementations.HashAdapter;
import com.gobarber.core.adapters.implementations.TokenAdapter;

import com.gobarber.domain.usecases.UsersUsecase;

public final class UserFactory {
  private UserFactory() {}

  public record UserModule(CreateUserService createUserService, CreateUserController createUserController) {

  }

  public static UserModule make(IUserRepository userRepository) {
    var usersUsecase = new UsersUsecase(userRepository);
    var hashAdapter = new HashAdapter();
    var tokenAdapter = new TokenAdapter();

    var createUserService = new CreateUserService(userRepository, usersUsecase, hashAdapter, tokenAdapter);
    var createUserController = new CreateUserController(createUserService);

    return new UserModule(createUserService, createUserController);
  }
}
