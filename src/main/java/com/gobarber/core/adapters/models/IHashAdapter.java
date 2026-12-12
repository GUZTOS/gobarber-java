package com.gobarber.core.adapters.models;

public interface IHashAdapter {
  String generateHash(String payload);
  boolean compareHash(String payload, String hashed);
}
