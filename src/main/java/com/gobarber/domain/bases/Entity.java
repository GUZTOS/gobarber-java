package com.gobarber.domain.bases;

import java.time.Instant;
import java.util.UUID;

public abstract class Entity<T> {
  protected final String _id;
  public T props;
  protected final Instant createdAt;
  protected Instant updatedAt;

  protected Entity(String id, T props, Instant createdAt, Instant updatedAt) {
    this._id = (id != null) ? id : UUID.randomUUID().toString();
    this.props = props;
    this.createdAt = (createdAt != null) ? createdAt : Instant.now();
    this.updatedAt = (updatedAt != null) ? updatedAt : Instant.now();
  }

  // Overload without using createdAt and updatedAt
  protected Entity(String id, T props) {
    this(id, props, null, null);
  }

  public String getId() {
    return this._id;
  }

  public Instant getCreatedAt() {
    return this.createdAt;
  }

  public Instant getUpdatedAt() {
    return this.updatedAt;
  }
}
