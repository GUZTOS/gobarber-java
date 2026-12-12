package com.gobarber.domain.usecases;

import com.gobarber.domain.interfaces.IUserRepository;

import com.gobarber.domain.entities.User;

import com.gobarber.domain.shared.errors.UserRepositoryError;

public class UsersUsecase {
  private final IUserRepository usersRepository;

  public UsersUsecase(IUserRepository usersRepository) {
    this.usersRepository = usersRepository;
  }

  public void checkUserAlreadyExists(String email) {
    if (this.usersRepository.findByEmail(email).isPresent()) {
      throw UserRepositoryError.alreadyExists(email);
    }
  }

  public User checkUserDoesNotExists(String id) {
    return this.usersRepository.findById(id).orElseThrow(() -> UserRepositoryError.notFound(id));
  }
}
