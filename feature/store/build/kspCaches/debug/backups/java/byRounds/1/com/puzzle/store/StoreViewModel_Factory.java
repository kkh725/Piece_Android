package com.puzzle.store;

import com.puzzle.domain.model.error.ErrorHelper;
import com.puzzle.domain.repository.BillingRepository;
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
  private final Provider<BillingRepository> billingRepositoryProvider;

  private final Provider<NavigationHelper> navigationHelperProvider;

  private final Provider<ErrorHelper> errorHelperProvider;

  public StoreViewModel_Factory(Provider<BillingRepository> billingRepositoryProvider,
      Provider<NavigationHelper> navigationHelperProvider,
      Provider<ErrorHelper> errorHelperProvider) {
    this.billingRepositoryProvider = billingRepositoryProvider;
    this.navigationHelperProvider = navigationHelperProvider;
    this.errorHelperProvider = errorHelperProvider;
  }

  @Override
  public StoreViewModel get() {
    return newInstance(billingRepositoryProvider.get(), navigationHelperProvider.get(), errorHelperProvider.get());
  }

  public static StoreViewModel_Factory create(
      javax.inject.Provider<BillingRepository> billingRepositoryProvider,
      javax.inject.Provider<NavigationHelper> navigationHelperProvider,
      javax.inject.Provider<ErrorHelper> errorHelperProvider) {
    return new StoreViewModel_Factory(Providers.asDaggerProvider(billingRepositoryProvider), Providers.asDaggerProvider(navigationHelperProvider), Providers.asDaggerProvider(errorHelperProvider));
  }

  public static StoreViewModel_Factory create(Provider<BillingRepository> billingRepositoryProvider,
      Provider<NavigationHelper> navigationHelperProvider,
      Provider<ErrorHelper> errorHelperProvider) {
    return new StoreViewModel_Factory(billingRepositoryProvider, navigationHelperProvider, errorHelperProvider);
  }

  public static StoreViewModel newInstance(BillingRepository billingRepository,
      NavigationHelper navigationHelper, ErrorHelper errorHelper) {
    return new StoreViewModel(billingRepository, navigationHelper, errorHelper);
  }
}
