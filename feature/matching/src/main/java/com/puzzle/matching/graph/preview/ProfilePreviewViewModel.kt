package com.puzzle.matching.graph.preview

import androidx.lifecycle.viewModelScope
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.suspendRunCatching
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.repository.ProfileRepository
import com.puzzle.matching.graph.preview.contract.ProfilePreviewIntent
import com.puzzle.matching.graph.preview.contract.ProfilePreviewState
import com.puzzle.navigation.MatchingGraph
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfilePreviewViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val navigationHelper: NavigationHelper,
    private val errorHelper: ErrorHelper,
) : BaseViewModel<ProfilePreviewState, ProfilePreviewIntent>(ProfilePreviewState()) {

    init {
        initProfilePreview()
    }

    private fun initProfilePreview() = viewModelScope.launch {
        val profileBasicJob = launch {
            suspendRunCatching {
                profileRepository.loadMyProfileBasic()
            }.onSuccess {
                setState {
                    copy(myProfileBasic = it.copy(birthdate = it.birthdate.substring(2, 4)))
                }
            }.onFailure { errorHelper.sendError(it) }
        }
        val valueTalksJob = launch {
            suspendRunCatching {
                profileRepository.getMyValueTalks()
            }.onSuccess {
                setState { copy(myValueTalks = it) }
            }.onFailure { errorHelper.sendError(it) }
        }
        val valuePicksJob = launch {
            suspendRunCatching {
                profileRepository.getMyValuePicks()
            }.onSuccess {
                setState { copy(myValuePicks = it) }
            }.onFailure { errorHelper.sendError(it) }
        }

        profileBasicJob.join()
        valueTalksJob.join()
        valuePicksJob.join()
    }

    override suspend fun processIntent(intent: ProfilePreviewIntent) {
        when (intent) {
            ProfilePreviewIntent.OnCloseClick -> moveToBackScreen()
        }
    }

    private fun moveToBackScreen() = navigationHelper.navigate(
        NavigationEvent.To(route = MatchingGraph.MatchingRoute, popUpTo = true)
    )
}
