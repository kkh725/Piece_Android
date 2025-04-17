package com.puzzle.presentation.di

import com.airbnb.mvrx.hilt.AssistedViewModelFactory
import com.airbnb.mvrx.hilt.MavericksViewModelComponent
import com.airbnb.mvrx.hilt.ViewModelKey
import com.puzzle.matching.graph.contact.ContactViewModel
import com.puzzle.notification.NotificationViewModel
import com.puzzle.profile.graph.basicprofile.BasicProfileViewModel
import com.puzzle.profile.graph.main.MainProfileViewModel
import com.puzzle.profile.graph.register.RegisterProfileViewModel
import com.puzzle.profile.graph.valuepick.ValuePickViewModel
import com.puzzle.profile.graph.valuetalk.ValueTalkViewModel
import com.puzzle.setting.graph.main.SettingViewModel
import com.puzzle.setting.graph.withdraw.WithdrawViewModel
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.multibindings.IntoMap

@Module
@InstallIn(MavericksViewModelComponent::class)
interface ViewModelsModule {
    @Binds
    @IntoMap
    @ViewModelKey(RegisterProfileViewModel::class)
    fun registerProfileViewModelFactory(factory: RegisterProfileViewModel.Factory): AssistedViewModelFactory<*, *>

    @Binds
    @IntoMap
    @ViewModelKey(MainProfileViewModel::class)
    fun mainProfileViewModelFactory(factory: MainProfileViewModel.Factory): AssistedViewModelFactory<*, *>

    @Binds
    @IntoMap
    @ViewModelKey(SettingViewModel::class)
    fun settingViewModelFactory(factory: SettingViewModel.Factory): AssistedViewModelFactory<*, *>

    @Binds
    @IntoMap
    @ViewModelKey(WithdrawViewModel::class)
    fun settingWithdrawViewModelFactory(factory: WithdrawViewModel.Factory): AssistedViewModelFactory<*, *>

    @Binds
    @IntoMap
    @ViewModelKey(ValueTalkViewModel::class)
    fun valueTalkViewModelFactory(factory: ValueTalkViewModel.Factory): AssistedViewModelFactory<*, *>

    @Binds
    @IntoMap
    @ViewModelKey(ValuePickViewModel::class)
    fun valuePickViewModelFactory(factory: ValuePickViewModel.Factory): AssistedViewModelFactory<*, *>

    @Binds
    @IntoMap
    @ViewModelKey(BasicProfileViewModel::class)
    fun basicProfileViewModelFactory(factory: BasicProfileViewModel.Factory): AssistedViewModelFactory<*, *>

    @Binds
    @IntoMap
    @ViewModelKey(ContactViewModel::class)
    fun contactViewModelFactory(factory: ContactViewModel.Factory): AssistedViewModelFactory<*, *>

    @Binds
    @IntoMap
    @ViewModelKey(NotificationViewModel::class)
    fun notificationViewModelFactory(factory: NotificationViewModel.Factory): AssistedViewModelFactory<*, *>
}
