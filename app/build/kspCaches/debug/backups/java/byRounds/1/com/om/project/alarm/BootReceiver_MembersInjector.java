package com.om.project.alarm;

import com.om.project.domain.usecase.GetEnabledAlarmsUseCase;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class BootReceiver_MembersInjector implements MembersInjector<BootReceiver> {
  private final Provider<GetEnabledAlarmsUseCase> getEnabledAlarmsUseCaseProvider;

  private final Provider<AlarmScheduler> alarmSchedulerProvider;

  public BootReceiver_MembersInjector(
      Provider<GetEnabledAlarmsUseCase> getEnabledAlarmsUseCaseProvider,
      Provider<AlarmScheduler> alarmSchedulerProvider) {
    this.getEnabledAlarmsUseCaseProvider = getEnabledAlarmsUseCaseProvider;
    this.alarmSchedulerProvider = alarmSchedulerProvider;
  }

  public static MembersInjector<BootReceiver> create(
      Provider<GetEnabledAlarmsUseCase> getEnabledAlarmsUseCaseProvider,
      Provider<AlarmScheduler> alarmSchedulerProvider) {
    return new BootReceiver_MembersInjector(getEnabledAlarmsUseCaseProvider, alarmSchedulerProvider);
  }

  @Override
  public void injectMembers(BootReceiver instance) {
    injectGetEnabledAlarmsUseCase(instance, getEnabledAlarmsUseCaseProvider.get());
    injectAlarmScheduler(instance, alarmSchedulerProvider.get());
  }

  @InjectedFieldSignature("com.om.project.alarm.BootReceiver.getEnabledAlarmsUseCase")
  public static void injectGetEnabledAlarmsUseCase(BootReceiver instance,
      GetEnabledAlarmsUseCase getEnabledAlarmsUseCase) {
    instance.getEnabledAlarmsUseCase = getEnabledAlarmsUseCase;
  }

  @InjectedFieldSignature("com.om.project.alarm.BootReceiver.alarmScheduler")
  public static void injectAlarmScheduler(BootReceiver instance, AlarmScheduler alarmScheduler) {
    instance.alarmScheduler = alarmScheduler;
  }
}
