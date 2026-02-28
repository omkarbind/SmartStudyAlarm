package com.om.project.alarm;

import com.om.project.tts.TTSHelper;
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
public final class AlarmService_MembersInjector implements MembersInjector<AlarmService> {
  private final Provider<TTSHelper> ttsHelperProvider;

  public AlarmService_MembersInjector(Provider<TTSHelper> ttsHelperProvider) {
    this.ttsHelperProvider = ttsHelperProvider;
  }

  public static MembersInjector<AlarmService> create(Provider<TTSHelper> ttsHelperProvider) {
    return new AlarmService_MembersInjector(ttsHelperProvider);
  }

  @Override
  public void injectMembers(AlarmService instance) {
    injectTtsHelper(instance, ttsHelperProvider.get());
  }

  @InjectedFieldSignature("com.om.project.alarm.AlarmService.ttsHelper")
  public static void injectTtsHelper(AlarmService instance, TTSHelper ttsHelper) {
    instance.ttsHelper = ttsHelper;
  }
}
