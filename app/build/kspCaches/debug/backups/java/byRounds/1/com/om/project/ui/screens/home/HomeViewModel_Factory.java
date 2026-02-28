package com.om.project.ui.screens.home;

import com.om.project.alarm.AlarmScheduler;
import com.om.project.domain.usecase.DeleteAlarmUseCase;
import com.om.project.domain.usecase.GetAllAlarmsUseCase;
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
public final class HomeViewModel_Factory implements Factory<HomeViewModel> {
  private final Provider<GetAllAlarmsUseCase> getAllAlarmsUseCaseProvider;

  private final Provider<UpdateAlarmUseCase> updateAlarmUseCaseProvider;

  private final Provider<DeleteAlarmUseCase> deleteAlarmUseCaseProvider;

  private final Provider<AlarmScheduler> alarmSchedulerProvider;

  public HomeViewModel_Factory(Provider<GetAllAlarmsUseCase> getAllAlarmsUseCaseProvider,
      Provider<UpdateAlarmUseCase> updateAlarmUseCaseProvider,
      Provider<DeleteAlarmUseCase> deleteAlarmUseCaseProvider,
      Provider<AlarmScheduler> alarmSchedulerProvider) {
    this.getAllAlarmsUseCaseProvider = getAllAlarmsUseCaseProvider;
    this.updateAlarmUseCaseProvider = updateAlarmUseCaseProvider;
    this.deleteAlarmUseCaseProvider = deleteAlarmUseCaseProvider;
    this.alarmSchedulerProvider = alarmSchedulerProvider;
  }

  @Override
  public HomeViewModel get() {
    return newInstance(getAllAlarmsUseCaseProvider.get(), updateAlarmUseCaseProvider.get(), deleteAlarmUseCaseProvider.get(), alarmSchedulerProvider.get());
  }

  public static HomeViewModel_Factory create(
      Provider<GetAllAlarmsUseCase> getAllAlarmsUseCaseProvider,
      Provider<UpdateAlarmUseCase> updateAlarmUseCaseProvider,
      Provider<DeleteAlarmUseCase> deleteAlarmUseCaseProvider,
      Provider<AlarmScheduler> alarmSchedulerProvider) {
    return new HomeViewModel_Factory(getAllAlarmsUseCaseProvider, updateAlarmUseCaseProvider, deleteAlarmUseCaseProvider, alarmSchedulerProvider);
  }

  public static HomeViewModel newInstance(GetAllAlarmsUseCase getAllAlarmsUseCase,
      UpdateAlarmUseCase updateAlarmUseCase, DeleteAlarmUseCase deleteAlarmUseCase,
      AlarmScheduler alarmScheduler) {
    return new HomeViewModel(getAllAlarmsUseCase, updateAlarmUseCase, deleteAlarmUseCase, alarmScheduler);
  }
}
