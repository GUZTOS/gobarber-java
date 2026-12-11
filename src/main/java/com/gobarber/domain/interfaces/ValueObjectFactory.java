package com.gobarber.domain.interfaces;

import com.gobarber.domain.bases.ValueObject;

import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;

// T stands for Type
public interface ValueObjectFactory<V extends ValueObject, T> {
  // [Upper Bounded Wildcard]: The ? operator means it accepts AppError or any
  // subclasses (e.g., InvalidNameError)
  Either<? extends AppError, V> create(T value);
}
