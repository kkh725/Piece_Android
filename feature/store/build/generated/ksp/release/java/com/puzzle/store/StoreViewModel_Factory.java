package com.puzzle.store;

import com.puzzle.navigation.NavigationHelper;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class StoreViewModel_Factory implements Factory<StoreViewModel> {
  private final Provider<NavigationHelper> navigationHelperProvider;

  public StoreViewModel_Factory(Provider<NavigationHelper> navigationHelperProvider) {
    this.navigationHelperProvider = navigationHelperProvider;
  }

  @Override
  public StoreViewModel get() {
    return newInstance(navigationHelperProvider.get());
  }

  public static StoreViewModel_Factory create(
      javax.inject.Provider<NavigationHelper> navigationHelperProvider) {
    return new StoreViewModel_Factory(Providers.asDaggerProvider(navigationHelperProvider));
  }

  public static StoreViewModel_Factory create(Provider<NavigationHelper> navigationHelperProvider) {
    return new StoreViewModel_Factory(navigationHelperProvider);
  }

  public static StoreViewModel newInstance(NavigationHelper navigationHelper) {
    return new StoreViewModel(navigationHelper);
  }
}
