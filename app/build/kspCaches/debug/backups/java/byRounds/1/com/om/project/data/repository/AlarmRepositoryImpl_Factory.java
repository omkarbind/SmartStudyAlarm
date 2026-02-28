package com.om.project.data.repository;

import com.om.project.data.local.dao.AlarmDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class AlarmRepositoryImpl_Factory implements Factory<AlarmRepositoryImpl> {
  private final Provider<AlarmDao> daoProvider;

  public AlarmRepositoryImpl_Factory(Provider<AlarmDao> daoProvider) {
    this.daoProvider = daoProvider;
  }

  @Override
  public AlarmRepositoryImpl get() {
    return newInstance(daoProvider.get());
  }

  public static AlarmRepositoryImpl_Factory create(Provider<AlarmDao> daoProvider) {
    return new AlarmRepositoryImpl_Factory(daoProvider);
  }

  public static AlarmRepositoryImpl newInstance(AlarmDao dao) {
    return new AlarmRepositoryImpl(dao);
  }
}
