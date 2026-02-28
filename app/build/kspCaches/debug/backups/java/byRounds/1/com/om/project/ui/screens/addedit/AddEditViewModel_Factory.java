package com.om.project.ui.screens.addedit;

import com.om.project.alarm.AlarmScheduler;
import com.om.project.domain.usecase.AddAlarmUseCase;
import com.om.project.domain.usecase.GetAlarmByIdUseCase;
import com.om.project.domain.usecase.UpdateAlarmUseCase;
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
public final class AddEditViewModel_Factory implements Factory<AddEditViewModel> {
  private final Provider<GetAlarmByIdUseCase> getAlarmByIdUseCaseProvider;

  private final Provider<AddAlarmUseCase> addAlarmUseCaseProvider;

  private final Provider<UpdateAlarmUseCase> updateAlarmUseCaseProvider;

  private final Provider<AlarmScheduler> alarmSchedulerProvider;

  public AddEditViewModel_Factory(Provider<GetAlarmByIdUseCase> getAlarmByIdUseCaseProvider,
      Provider<AddAlarmUseCase> addAlarmUseCaseProvider,
      Provider<UpdateAlarmUseCase> updateAlarmUseCaseProvider,
      Provider<AlarmScheduler> alarmSchedulerProvider) {
    this.getAlarmByIdUseCaseProvider = getAlarmByIdUseCaseProvider;
    this.addAlarmUseCaseProvider = addAlarmUseCaseProvider;
    this.updateAlarmUseCaseProvider = updateAlarmUseCaseProvider;
    this.alarmSchedulerProvider = alarmSchedulerProvider;
  }

  @Override
  public AddEditViewModel get() {
    return newInstance(getAlarmByIdUseCaseProvider.get(), addAlarmUseCaseProvider.get(), updateAlarmUseCaseProvider.get(), alarmSchedulerProvider.get());
  }

  public static AddEditViewModel_Factory create(
      Provider<GetAlarmByIdUseCase> getAlarmByIdUseCaseProvider,
      Provider<AddAlarmUseCase> addAlarmUseCaseProvider,
      Provider<UpdateAlarmUseCase> updateAlarmUseCaseProvider,
      Provider<AlarmScheduler> alarmSchedulerProvider) {
    return new AddEditViewModel_Factory(getAlarmByIdUseCaseProvider, addAlarmUseCaseProvider, updateAlarmUseCaseProvider, alarmSchedulerProvider);
  }

  public static AddEditViewModel newInstance(GetAlarmByIdUseCase getAlarmByIdUseCase,
      AddAlarmUseCase addAlarmUseCase, UpdateAlarmUseCase updateAlarmUseCase,
      AlarmScheduler alarmScheduler) {
    return new AddEditViewModel(getAlarmByIdUseCase, addAlarmUseCase, updateAlarmUseCase, alarmScheduler);
  }
}
