package com.gobarber.domain.interfaces;

import java.util.Optional;

import com.gobarber.domain.entities.User;

public interface IUserRepository {
  Optional<User> findById(String id);
  Optional<User> findByEmail(String email);
  User save(User user);
}
