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
public final class GetEnabledAlarmsUseCase_Factory implements Factory<GetEnabledAlarmsUseCase> {
  private final Provider<AlarmRepository> repositoryProvider;

  public GetEnabledAlarmsUseCase_Factory(Provider<AlarmRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public GetEnabledAlarmsUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static GetEnabledAlarmsUseCase_Factory create(
      Provider<AlarmRepository> repositoryProvider) {
    return new GetEnabledAlarmsUseCase_Factory(repositoryProvider);
  }

  public static GetEnabledAlarmsUseCase newInstance(AlarmRepository repository) {
    return new GetEnabledAlarmsUseCase(repository);
  }
}
