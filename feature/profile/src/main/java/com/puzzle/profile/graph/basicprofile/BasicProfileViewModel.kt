package com.puzzle.profile.graph.basicprofile

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewModelScope
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.event.EventHelper
import com.puzzle.common.event.PieceEvent
import com.puzzle.common.suspendRunCatching
import com.puzzle.common.toBirthDate
import com.puzzle.common.toCompactDateString
import com.puzzle.common.ui.BottomSheetContent
import com.puzzle.common.ui.SnackBarState
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.model.profile.ContactType
import com.puzzle.domain.repository.ProfileRepository
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationHelper
import com.puzzle.profile.graph.basicprofile.contract.BasicProfileIntent
import com.puzzle.profile.graph.basicprofile.contract.BasicProfileState
import com.puzzle.profile.graph.basicprofile.contract.BasicProfileState.ScreenState
import com.puzzle.profile.ui.InputState
import com.puzzle.profile.ui.InputState.Companion.getBirthDateInputState
import com.puzzle.profile.ui.InputState.Companion.getBooleanState
import com.puzzle.profile.ui.InputState.Companion.getContactsInputState
import com.puzzle.profile.ui.InputState.Companion.getHeightInputState
import com.puzzle.profile.ui.InputState.Companion.getStringInputState
import com.puzzle.profile.ui.InputState.Companion.getWeightInputState
import com.puzzle.profile.ui.NickNameGuide
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BasicProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    internal val navigationHelper: NavigationHelper,
    private val eventHelper: EventHelper,
    private val errorHelper: ErrorHelper,
) : BaseViewModel<BasicProfileState, BasicProfileIntent>(BasicProfileState()) {
    private val initialState: BasicProfileState = BasicProfileState()

    init {
        initMyProfile()
    }

    private fun initMyProfile() = viewModelScope.launch {
        suspendRunCatching {
            profileRepository.loadMyProfileBasic()
        }.onSuccess {
            setState {
                copy(
                    description = it.description,
                    nickname = it.nickname,
                    birthdate = it.birthdate.toCompactDateString(),
                    height = it.height.toString(),
                    weight = it.weight.toString(),
                    location = it.location,
                    job = it.job,
                    isSmoke = it.isSmoke(),
                    isSnsActive = it.isSnsActive(),
                    imageUrl = it.imageUrl,
                    pendingImageUrl = it.pendingImageUrl,
                    contacts = it.contacts,
                )
            }
        }.onFailure { errorHelper.sendError(it) }
    }

    override suspend fun processIntent(intent: BasicProfileIntent) {
        when (intent) {
            BasicProfileIntent.OnBackClick -> moveToBackScreen()
            is BasicProfileIntent.UpdateNickName -> updateNickName(intent.nickName)
            BasicProfileIntent.CheckNickNameDuplication -> checkNickNameDuplication()
            BasicProfileIntent.SaveBasicProfile -> saveBasicProfile()
            is BasicProfileIntent.UpdateDescribeMySelf -> updateDescription(intent.description)
            is BasicProfileIntent.UpdateBirthday -> updateBirthdate(intent.birthday)
            is BasicProfileIntent.UpdateHeight -> updateHeight(intent.height)
            is BasicProfileIntent.UpdateWeight -> updateWeight(intent.weight)
            is BasicProfileIntent.UpdateJob -> updateJob(intent.job)
            is BasicProfileIntent.UpdateRegion -> updateLocation(intent.region)
            is BasicProfileIntent.UpdateSmokingStatus -> updateIsSmoke(intent.isSmoke)
            is BasicProfileIntent.UpdateSnsActivity -> updateIsSnsActive(intent.isSnsActivity)
            is BasicProfileIntent.AddContact -> addContact(intent.contactType)
            is BasicProfileIntent.DeleteContact -> deleteContact(intent.idx)
            is BasicProfileIntent.UpdateContact -> updateContact(intent.idx, intent.contact)
            is BasicProfileIntent.ShowBottomSheet -> showBottomSheet(intent.content)
            BasicProfileIntent.HideBottomSheet -> hideBottomSheet()
            is BasicProfileIntent.UpdateProfileImage -> updateProfileImage(intent.imageUrl)
        }
    }

    private fun moveToBackScreen() {
        navigationHelper.navigate(NavigationEvent.Up)
    }

    private fun saveBasicProfile() {
        viewModelScope.launch {
            val updatedState = currentState.copy(
                nickNameGuide = currentState.nickNameStateInSavingProfile,
                descriptionInputState = getStringInputState(currentState.description),
                imageUrlInputState = getStringInputState(currentState.imageUrl),
                birthdateInputState = getBirthDateInputState(currentState.birthdate),
                locationInputState = getStringInputState(currentState.location),
                heightInputState = getHeightInputState(
                    fieldValue = currentState.height,
                    isInSave = true,
                ),
                weightInputState = getWeightInputState(
                    fieldValue = currentState.weight,
                    isInSave = true,
                ),
                jobInputState = getStringInputState(currentState.job),
                isSmokeInputState = getBooleanState(currentState.isSmoke),
                isSnsActiveInputState = getBooleanState(currentState.isSnsActive),
                contactsInputState = getContactsInputState(currentState.contacts),
            )

            setState { updatedState }

            if (updatedState.isInputFieldIncomplete) {
                eventHelper.sendEvent(
                    PieceEvent.ShowSnackBar(SnackBarState.Info(message = "모든 항목을 작성해 주세요"))
                )
                return@launch
            }

            suspendRunCatching {
                profileRepository.updateMyProfileBasic(
                    description = currentState.description,
                    nickname = currentState.nickname,
                    birthdate = currentState.birthdate.toBirthDate(),
                    height = currentState.height.toInt(),
                    weight = currentState.weight.toInt(),
                    location = currentState.location,
                    job = currentState.job,
                    smokingStatus = if (currentState.isSmoke == true) "흡연" else "비흡연",
                    snsActivityLevel = if (currentState.isSnsActive == true) "활동" else "은둔",
                    imageUrl = currentState.imageUrl,
                    contacts = currentState.contacts,
                )
            }.onSuccess {
                setState {
                    copy(
                        profileScreenState = ScreenState.SAVED,
                        pendingImageUrl = if (initialState.imageUrl != updatedState.imageUrl) updatedState.imageUrl
                        else null,
                    )
                }
                eventHelper.sendEvent(PieceEvent.ShowSnackBar(SnackBarState.TextOnly("프로필이 수정되었어요")))
            }.onFailure {
                setState { copy(profileScreenState = ScreenState.SAVE_FAILED) }
                errorHelper.sendError(it)
            }
        }
    }

    private fun checkNickNameDuplication() {
        viewModelScope.launch {
            suspendRunCatching {
                profileRepository.checkNickname(currentState.nickname)
            }.onSuccess { result ->
                setState {
                    copy(
                        isCheckingButtonEnabled = !result,
                        nickNameGuide = if (result) NickNameGuide.AVAILABLE
                        else NickNameGuide.ALREADY_IN_USE,
                    )
                }
            }.onFailure { errorHelper.sendError(it) }
        }
    }

    private fun updateNickName(nickName: String) {
        setState {
            val newState = copy(
                nickname = nickName,
                nickNameGuide = NickNameGuide.fromLengthCheck(nickname),
            )

            val isProfileEdited = newState != initialState
            val isCheckingButtonEnabled = isProfileEdited
                    && NickNameGuide.isSavable(nickName)

            newState.copy(
                profileScreenState = if (isProfileEdited) ScreenState.EDITING else profileScreenState,
                isCheckingButtonEnabled = isCheckingButtonEnabled,
            )
        }
    }

    private fun updateDescription(description: String) {
        setState {
            val newState = copy(description = description)

            val isProfileEdited = newState != initialState
            newState.copy(
                profileScreenState = if (isProfileEdited) ScreenState.EDITING else profileScreenState,
                descriptionInputState = InputState.DEFAULT,
            )
        }
    }

    private fun updateBirthdate(birthdate: String) {
        setState {
            val newState = copy(birthdate = birthdate)
            val isProfileEdited = newState != initialState

            newState.copy(
                profileScreenState = if (isProfileEdited) ScreenState.EDITING else profileScreenState,
                birthdateInputState = InputState.DEFAULT,
            )
        }
    }

    private fun updateHeight(height: String) {
        setState {
            val newState = copy(height = height)
            val isProfileEdited = newState != initialState
            newState.copy(
                profileScreenState = if (isProfileEdited) ScreenState.EDITING else profileScreenState,
                heightInputState = getHeightInputState(
                    fieldValue = newState.height,
                    isInSave = true,
                ),
            )
        }
    }

    private fun updateWeight(weight: String) {
        setState {
            val newState = copy(weight = weight)

            val isProfileEdited = newState != initialState
            newState.copy(
                profileScreenState = if (isProfileEdited) ScreenState.EDITING else profileScreenState,
                weightInputState = getWeightInputState(
                    fieldValue = newState.weight,
                    isInSave = true,
                ),
            )
        }
    }

    private fun updateJob(job: String) {
        setState {
            val newState = copy(job = job)

            val isProfileEdited = newState != initialState

            newState.copy(
                profileScreenState = if (isProfileEdited) ScreenState.EDITING else profileScreenState,
                jobInputState = InputState.DEFAULT,
            )
        }
        eventHelper.sendEvent(PieceEvent.HideBottomSheet)
    }

    private fun updateLocation(location: String) {
        setState {
            val newState = copy(location = location)

            val isProfileEdited = newState != initialState

            newState.copy(
                profileScreenState = if (isProfileEdited) ScreenState.EDITING else profileScreenState,
                locationInputState = InputState.DEFAULT,
            )
        }
        eventHelper.sendEvent(PieceEvent.HideBottomSheet)
    }

    private fun updateIsSmoke(isSmoke: Boolean) {
        setState {
            val newState = copy(isSmoke = isSmoke)

            val isProfileEdited = newState != initialState

            newState.copy(
                profileScreenState = if (isProfileEdited) ScreenState.EDITING else profileScreenState,
            )
        }
    }

    private fun updateIsSnsActive(isSnsActive: Boolean) {
        setState {
            val newState = copy(isSnsActive = isSnsActive)

            val isProfileEdited = newState != initialState

            newState.copy(
                profileScreenState = if (isProfileEdited) ScreenState.EDITING else profileScreenState,
            )
        }
    }

    private fun addContact(contactType: ContactType) {
        setState {
            val newContacts = contacts.toMutableList().apply {
                add(Contact(type = contactType, content = ""))
            }
            val newState = copy(
                contacts = newContacts,
                profileScreenState = ScreenState.SAVED,
            )

            val isProfileEdited = newState != initialState

            newState.copy(
                profileScreenState = if (isProfileEdited) ScreenState.EDITING else profileScreenState,
            )
        }

        eventHelper.sendEvent(PieceEvent.HideBottomSheet)
    }

    private fun deleteContact(idx: Int) {
        setState {
            val newContacts = contacts.toMutableList().apply {
                removeAt(idx)
            }

            val newState = copy(
                contacts = newContacts,
                profileScreenState = ScreenState.SAVED,
            )

            val isProfileEdited = newState != initialState

            newState.copy(
                profileScreenState = if (isProfileEdited) ScreenState.EDITING else profileScreenState,
            )
        }
    }

    private fun updateContact(idx: Int, contact: Contact) {
        setState {
            val newContacts = contacts.toMutableList().apply {
                set(idx, contact)
            }

            val newState = copy(
                contacts = newContacts,
                profileScreenState = ScreenState.SAVED,
            )

            val isProfileEdited = newState != initialState

            newState.copy(
                profileScreenState = if (isProfileEdited) ScreenState.EDITING else profileScreenState,
            )
        }
    }

    private fun updateProfileImage(url: String) {
        setState {
            val newState = copy(
                imageUrl = url,
                imageUrlInputState = InputState.DEFAULT,
            )

            val isProfileEdited = newState != initialState

            newState.copy(
                profileScreenState = if (isProfileEdited) ScreenState.EDITING else profileScreenState,
            )
        }
    }

    private fun showBottomSheet(content: @Composable () -> Unit) {
        eventHelper.sendEvent(PieceEvent.ShowBottomSheet(BottomSheetContent(content)))
    }

    private fun hideBottomSheet() {
        eventHelper.sendEvent(PieceEvent.HideBottomSheet)
    }
}
