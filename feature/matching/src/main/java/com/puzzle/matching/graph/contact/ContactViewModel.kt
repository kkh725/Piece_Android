package com.puzzle.matching.graph.contact

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.event.EventHelper
import com.puzzle.common.event.PieceEvent
import com.puzzle.common.suspendRunCatching
import com.puzzle.common.ui.SnackBarState
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.model.error.HttpResponseException
import com.puzzle.domain.model.error.PieceErrorCode
import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.repository.MatchingRepository
import com.puzzle.matching.graph.contact.contract.ContactIntent
import com.puzzle.matching.graph.contact.contract.ContactState
import com.puzzle.navigation.MatchingGraph
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationEvent.To
import com.puzzle.navigation.NavigationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactViewModel @Inject constructor(
    private val matchingRepository: MatchingRepository,
    internal val navigationHelper: NavigationHelper,
    private val eventHelper: EventHelper,
    private val errorHelper: ErrorHelper,
    savedStateHandle: SavedStateHandle
) : BaseViewModel<ContactState, ContactIntent>(ContactState()) {

    private val matchId: Int =
        savedStateHandle["matchId"]
            ?: -1

    init {
        initContactInfo()
    }

    private fun initContactInfo() = viewModelScope.launch {
        val opponentContactsJob = launch {
            suspendRunCatching {
                matchingRepository.getOpponentContacts(matchId = matchId)
            }.onSuccess { response ->
                setState {
                    copy(
                        nickName = response.nickname,
                        contacts = response.contacts.toPersistentList(),
                        imageUrl = response.imageUrl,
                        selectedContact = response.contacts.firstOrNull()
                    )
                }
            }.onFailure {
                handleContactError(it)
            }
        }

        val isFirstMatchingJob = launch {
            val response = matchingRepository.isFirstMatching()
            setState { copy(isFirstMatching = response) }
        }

        opponentContactsJob.join()
        isFirstMatchingJob.join()
    }

    override suspend fun processIntent(intent: ContactIntent) {
        when (intent) {
            ContactIntent.OnCloseClick -> navigationHelper.navigate(NavigationEvent.Up)
            is ContactIntent.OnContactClick -> updateSelectedContact(intent.selectedContact)
        }
    }

    private fun updateSelectedContact(selectedContact: Contact) {
        setState {
            copy(selectedContact = selectedContact)
        }
    }

    private suspend fun handleContactError(throwable: Throwable) {

        (throwable as? HttpResponseException)?.let {
            when(it.errorCode){
                PieceErrorCode.CONTACT_NOT_PURCHASED -> {
                    eventHelper.sendEvent(
                        PieceEvent.ShowSnackBar(SnackBarState.Info(PieceErrorCode.NOTFOUND_MATCH.msg))
                    )
                    navigationHelper.navigate(
                        To(route = MatchingGraph.MatchingRoute, popUpTo = true)
                    )
                }

                else -> errorHelper.sendError(throwable)
            }

            return
        }

        errorHelper.sendError(throwable)
    }
}
