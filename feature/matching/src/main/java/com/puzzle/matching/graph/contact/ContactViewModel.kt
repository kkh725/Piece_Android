package com.puzzle.matching.graph.contact

import androidx.lifecycle.viewModelScope
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.suspendRunCatching
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.repository.MatchingRepository
import com.puzzle.matching.graph.contact.contract.ContactIntent
import com.puzzle.matching.graph.contact.contract.ContactState
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactViewModel @Inject constructor(
    private val matchingRepository: MatchingRepository,
    internal val navigationHelper: NavigationHelper,
    private val errorHelper: ErrorHelper,
) : BaseViewModel<ContactState, ContactIntent>(ContactState()) {

    init {
        initContactInfo()
    }

    private fun initContactInfo() = viewModelScope.launch {
        val opponentProfileJob = launch {
            suspendRunCatching {
                matchingRepository.getOpponentProfile()
            }.onSuccess { response ->
                setState {
                    copy(
                        nickName = response.nickname,
                        imageUrl = response.imageUrl,
                    )
                }
            }.onFailure { errorHelper.sendError(it) }
        }

        val opponentContactsJob = launch {
            suspendRunCatching {
                matchingRepository.getOpponentContacts()
            }.onSuccess { response ->
                setState {
                    copy(
                        contacts = response,
                        selectedContact = response.first()
                    )
                }
            }.onFailure { errorHelper.sendError(it) }
        }

        val isFirstMatchingJob = launch {
            val response = matchingRepository.isFirstMatching()
            setState { copy(isFirstMatching = response) }
        }

        opponentProfileJob.join()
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
}
