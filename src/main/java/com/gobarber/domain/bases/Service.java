package com.gobarber.domain.bases;

import com.gobarber.domain.interfaces.EntityFactory;

import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.AppError;

public abstract class Service<Request extends Service.ServiceRequest, Response extends Service.ServiceResponse<?>, Repository, Usecase, Factory extends EntityFactory<?, ?, ?>> {
  public interface ServiceRequest {}
  public interface ServiceOutput {}
  public interface ServiceResponse<O extends ServiceOutput> {
    O output();
  }

  protected final Repository repository;
  protected final Usecase usecase;
  protected final Factory entityFactory;

  protected Service(Repository repository, Usecase usecase, Factory entityFactory) {
    this.repository = repository;
    this.usecase = usecase;
    this.entityFactory = entityFactory;
  }

  protected Service(Repository repository, Factory entityFactory) {
    this(repository, null, entityFactory);
  }

  public abstract Either<AppError, Response> handle(Request request);
}
