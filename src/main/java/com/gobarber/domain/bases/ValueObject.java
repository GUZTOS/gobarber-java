package com.gobarber.domain.bases;

public abstract class ValueObject<T> {
  public final T value;

  protected ValueObject(T value) {
    this.value = value;
  }
}
