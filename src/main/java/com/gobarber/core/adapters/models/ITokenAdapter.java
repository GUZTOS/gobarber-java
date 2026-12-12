package com.gobarber.core.adapters.models;

import java.util.Optional;

public interface ITokenAdapter {
  String createToken(String payload);
  Optional<String> verifyToken(String token);
}
