package com.puzzle.profile.graph.main

import androidx.lifecycle.viewModelScope
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.toBirthYear
import com.puzzle.common.suspendRunCatching
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.repository.ProfileRepository
import com.puzzle.navigation.NavigationEvent.To
import com.puzzle.navigation.NavigationHelper
import com.puzzle.navigation.NotificationRoute
import com.puzzle.navigation.ProfileGraph
import com.puzzle.profile.graph.main.contract.MainProfileIntent
import com.puzzle.profile.graph.main.contract.MainProfileState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    internal val navigationHelper: NavigationHelper,
    private val errorHelper: ErrorHelper,
) : BaseViewModel<MainProfileState, MainProfileIntent>(MainProfileState()) {
    internal fun initMainProfile() = viewModelScope.launch {
        suspendRunCatching {
            profileRepository.loadMyProfileBasic()
        }.onSuccess {
            setState {
                copy(
                    selfDescription = it.description,
                    nickName = it.nickname,
                    age = it.age,
                    birthYear = it.birthdate.toBirthYear(),
                    height = it.height,
                    weight = it.weight,
                    location = it.location,
                    job = it.job,
                    smokingStatus = it.smokingStatus,
                    imageUrl = it.imageUrl,
                )
            }
        }.onFailure { errorHelper.sendError(it) }
    }

    override suspend fun processIntent(intent: MainProfileIntent) {
        when (intent) {
            MainProfileIntent.OnValueTalkClick -> moveToValueTalkScreen()
            MainProfileIntent.OnBasicProfileClick -> moveToBasicProfileScreen()
            MainProfileIntent.OnValuePickClick -> moveToValuePickScreen()
            MainProfileIntent.OnNotificationClick -> navigationHelper.navigate(To(NotificationRoute))
        }
    }

    private fun moveToValuePickScreen() {
        navigationHelper.navigate(To(ProfileGraph.ValuePickProfileRoute))
    }

    private fun moveToBasicProfileScreen() {
        navigationHelper.navigate(To(ProfileGraph.BasicProfileRoute))
    }

    private fun moveToValueTalkScreen() {
        navigationHelper.navigate(To(ProfileGraph.ValueTalkProfileRoute))
    }
}
