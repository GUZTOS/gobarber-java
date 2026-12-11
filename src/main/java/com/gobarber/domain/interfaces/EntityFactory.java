package com.gobarber.domain.interfaces;

import com.gobarber.domain.bases.Entity;

import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;

// C stands for Create
// U stands for Update
public interface EntityFactory<E extends Entity, C, U> {
  Either<AppError, E> create(C props);
  Either<AppError, E> update(E current, U props);
}
