package com.puzzle.auth.graph.signup

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.puzzle.auth.graph.signup.contract.SignUpIntent
import com.puzzle.auth.graph.signup.contract.SignUpState
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.event.EventHelper
import com.puzzle.common.event.PieceEvent
import com.puzzle.common.suspendRunCatching
import com.puzzle.common.ui.SnackBarState
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.repository.TermsRepository
import com.puzzle.domain.usecase.match.BlockPhoneNumbersUseCase
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationHelper
import com.puzzle.navigation.ProfileGraph
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val termsRepository: TermsRepository,
    private val blockPhoneNumbersUseCase: BlockPhoneNumbersUseCase,
    private val navigationHelper: NavigationHelper,
    private val errorHelper: ErrorHelper,
    private val savedStateHandle: SavedStateHandle,
    internal val eventHelper: EventHelper,
) : BaseViewModel<SignUpState, SignUpIntent>(
    SignUpState(
        currentPage = savedStateHandle.get<SignUpState.SignUpPage>(KEY_CURRENT_PAGE)
            ?: SignUpState.SignUpPage.TermPage
    )
) {
    companion object {
        private const val KEY_CURRENT_PAGE = "current_page"
    }

    init {
        fetchTerms()
    }

    override suspend fun processIntent(intent: SignUpIntent) {
        when (intent) {
            is SignUpIntent.CheckAllTerms -> checkAllTerms()
            is SignUpIntent.CheckTerm -> checkTerm(intent.termId)
            is SignUpIntent.AgreeTerm -> agreeTerm(intent.termId)
            is SignUpIntent.OnTermDetailClick -> onTermDetailClick()
            is SignUpIntent.OnBackClick -> onBackClick()
            is SignUpIntent.OnNextClick -> onNextClick()
            is SignUpIntent.OnDisEnabledButtonClick -> eventHelper.sendEvent(
                PieceEvent.ShowSnackBar(SnackBarState.TextOnly("필수 권한을 허용해주세요"))
            )

            is SignUpIntent.OnAvoidAcquaintancesClick -> blockContacts(intent.phoneNumbers)
            is SignUpIntent.OnGenerateProfileClick -> navigationHelper.navigate(
                NavigationEvent.To(ProfileGraph.RegisterProfileRoute)
            )
        }
    }

    private fun updatePage(newPage: SignUpState.SignUpPage) {
        savedStateHandle[KEY_CURRENT_PAGE] = newPage
        setState { copy(currentPage = newPage) }
    }

    private fun fetchTerms() = viewModelScope.launch {
        suspendRunCatching {
            termsRepository.getTerms()
        }.onSuccess {
            setState { copy(terms = it) }
        }.onFailure { errorHelper.sendError(it) }
    }

    private fun checkTerm(termId: Int) = setState {
        val updatedTermsCheckedInfo = termsCheckedInfo.toMutableMap()
            .apply { this[termId] = !(this[termId] ?: false) }
            .toMap()

        copy(termsCheckedInfo = updatedTermsCheckedInfo)
    }

    private fun agreeTerm(termId: Int) {
        savedStateHandle[KEY_CURRENT_PAGE] = SignUpState.SignUpPage.TermPage
        setState {
            val updatedTermsCheckedInfo = termsCheckedInfo.toMutableMap()
                .apply { this[termId] = true }
                .toMap()
            copy(
                termsCheckedInfo = updatedTermsCheckedInfo,
                currentPage = SignUpState.SignUpPage.TermPage
            )
        }
    }

    private fun checkAllTerms() = setState {
        val updatedTermsCheckedInfo = if (areAllRequiredTermsAgreed) {
            emptyMap()
        } else {
            terms.associate { termInfo -> termInfo.id to true }
        }

        copy(termsCheckedInfo = updatedTermsCheckedInfo)
    }

    private fun onTermDetailClick() {
        updatePage(SignUpState.SignUpPage.TermDetailPage)
    }

    private fun onBackClick() {
        if (currentState.currentPage == SignUpState.SignUpPage.TermPage) {
            navigationHelper.navigate(NavigationEvent.Up)
            return
        }

        SignUpState.SignUpPage.getPreviousPage(currentState.currentPage)?.let { prevPage ->
            updatePage(prevPage)
        }
    }

    private fun onNextClick() {
        val currentPage = currentState.currentPage
        val nextPage = SignUpState.SignUpPage.getNextPage(currentPage)

        if (currentPage == SignUpState.SignUpPage.TermPage) {
            viewModelScope.launch {
                val agreeTermsIds = currentState.termsCheckedInfo.filter { it.value }.map { it.key }
                suspendRunCatching {
                    termsRepository.agreeTerms(agreeTermsIds)
                }.onSuccess {
                    nextPage?.let { updatePage(it) }
                }.onFailure {
                    errorHelper.sendError(it)
                }
            }
        } else {
            nextPage?.let { updatePage(it) }
        }
    }

    private fun blockContacts(phoneNumbers: List<String>) = viewModelScope.launch {
        suspendRunCatching {
            blockPhoneNumbersUseCase(phoneNumbers)
        }.onSuccess {
            setState { copy(isBlockContactsDone = true) }
            delay(2100L)
            onNextClick()
        }.onFailure { errorHelper.sendError(it) }
    }
}
