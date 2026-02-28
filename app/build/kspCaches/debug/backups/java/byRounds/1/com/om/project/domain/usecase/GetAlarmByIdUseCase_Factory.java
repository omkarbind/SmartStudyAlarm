package com.om.project.domain.usecase;

import com.om.project.domain.repository.AlarmRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation"
})
public final class GetAlarmByIdUseCase_Factory implements Factory<GetAlarmByIdUseCase> {
  private final Provider<AlarmRepository> repositoryProvider;

  public GetAlarmByIdUseCase_Factory(Provider<AlarmRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public GetAlarmByIdUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static GetAlarmByIdUseCase_Factory create(Provider<AlarmRepository> repositoryProvider) {
    return new GetAlarmByIdUseCase_Factory(repositoryProvider);
  }

  public static GetAlarmByIdUseCase newInstance(AlarmRepository repository) {
    return new GetAlarmByIdUseCase(repository);
  }
}
