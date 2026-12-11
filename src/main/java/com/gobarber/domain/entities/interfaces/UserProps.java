package com.gobarber.domain.entities.interfaces;

import com.gobarber.domain.entities.modules.Name;

// Replace for Value Objects
public record UserProps(Name name, String email, String password, String location, String avatar) {
  public UserProps(Name name, String email, String password, String location) {
    this(name, email, password, location, null);
  }
}
