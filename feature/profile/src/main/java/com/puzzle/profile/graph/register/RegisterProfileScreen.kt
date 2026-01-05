package com.puzzle.profile.graph.register

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.common.ui.PiecePageTransitionAnimation
import com.puzzle.common.ui.addFocusCleaner
import com.puzzle.common.ui.blur
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PiecePageIndicator
import com.puzzle.designsystem.component.PieceSolidButton
import com.puzzle.designsystem.component.PieceSubBackTopBar
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.model.user.UserRole
import com.puzzle.profile.graph.register.contract.RegisterProfileIntent
import com.puzzle.profile.graph.register.contract.RegisterProfileState
import com.puzzle.profile.graph.register.dialog.ProfileWarningDialog
import com.puzzle.profile.graph.register.model.ValuePickRegisterRO
import com.puzzle.profile.graph.register.model.ValueTalkRegisterRO
import com.puzzle.profile.graph.register.page.AiLoadingPage
import com.puzzle.profile.graph.register.page.BasicProfilePage
import com.puzzle.profile.graph.register.page.CompletePage
import com.puzzle.profile.graph.register.page.ValuePickPage
import com.puzzle.profile.graph.register.page.ValueTalkPage
import com.puzzle.profile.ui.bottomsheet.ContactBottomSheet
import com.puzzle.profile.ui.bottomsheet.JobBottomSheet
import com.puzzle.profile.ui.bottomsheet.LocationBottomSheet

@Composable
internal fun RegisterProfileRoute(
    viewModel: RegisterProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    RegisterProfileScreen(
        state = state,
        onSaveClick = { viewModel.onIntent(RegisterProfileIntent.OnSaveClick(it)) },
        onBackClick = { viewModel.onIntent(RegisterProfileIntent.OnBackClick) },
        onProfileImageChanged = { viewModel.onIntent(RegisterProfileIntent.OnProfileImageChanged(it)) },
        onDuplicationCheckClick = { viewModel.onIntent(RegisterProfileIntent.OnDuplicationCheckClick) },
        onNickNameChanged = { viewModel.onIntent(RegisterProfileIntent.OnNickNameChange(it)) },
        onDescribeMySelfChanged = {
            viewModel.onIntent(RegisterProfileIntent.OnSelfDescriptionChange(it))
        },
        onBirthdateChanged = { viewModel.onIntent(RegisterProfileIntent.OnBirthdateChange(it)) },
        onHeightChanged = { viewModel.onIntent(RegisterProfileIntent.OnHeightChange(it)) },
        onWeightChanged = { viewModel.onIntent(RegisterProfileIntent.OnWeightChange(it)) },
        onSmokingStatusChanged = { viewModel.onIntent(RegisterProfileIntent.OnIsSmokeClick(it)) },
        onSnsActivityChanged = { viewModel.onIntent(RegisterProfileIntent.OnSnsActivityClick(it)) },
        onAddContactClick = {
            viewModel.onIntent(
                RegisterProfileIntent.ShowBottomSheet {
                    ContactBottomSheet(
                        usingContactType = state.usingSnsPlatforms,
                        isEdit = false,
                        onButtonClicked = {
                            viewModel.onIntent(RegisterProfileIntent.OnAddContactClick(it))
                        },
                    )
                }
            )
        },
        onSnsPlatformChange = { idx ->
            viewModel.onIntent(
                RegisterProfileIntent.ShowBottomSheet {
                    ContactBottomSheet(
                        usingContactType = state.usingSnsPlatforms,
                        nowContactType = state.contacts[idx].type,
                        isEdit = true,
                        onButtonClicked = {
                            viewModel.onIntent(
                                RegisterProfileIntent.OnContactSelect(
                                    idx, state.contacts[idx].copy(type = it)
                                )
                            )

                            viewModel.onIntent(RegisterProfileIntent.HideBottomSheet)
                        },
                    )
                }
            )
        },
        onJobDropDownClicked = {
            viewModel.onIntent(
                RegisterProfileIntent.ShowBottomSheet {
                    JobBottomSheet(
                        selectedJob = state.job,
                        updateSelectJob = {
                            viewModel.onIntent(
                                RegisterProfileIntent.OnJobClick(it)
                            )
                        },
                    )
                }
            )
        },
        onLocationDropDownClicked = {
            viewModel.onIntent(
                RegisterProfileIntent.ShowBottomSheet {
                    LocationBottomSheet(
                        selectedLocation = state.location,
                        updateSelectLocation = {
                            viewModel.onIntent(RegisterProfileIntent.OnRegionClick(it))
                        },
                    )
                }
            )
        },
        onDeleteContactClick = { viewModel.onIntent(RegisterProfileIntent.OnDeleteContactClick(it)) },
        onContactChange = { idx, contact ->
            viewModel.onIntent(RegisterProfileIntent.OnContactSelect(idx, contact))
        },
        onHomeClick = { viewModel.onIntent(RegisterProfileIntent.OnHomeClick) },
        onCheckMyProfileClick = {
            viewModel.onIntent(RegisterProfileIntent.OnCheckMyProfileClick)
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RegisterProfileScreen(
    state: RegisterProfileState,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onSaveClick: (RegisterProfileState) -> Unit,
    onProfileImageChanged: (String) -> Unit,
    onDuplicationCheckClick: () -> Unit,
    onNickNameChanged: (String) -> Unit,
    onDescribeMySelfChanged: (String) -> Unit,
    onBirthdateChanged: (String) -> Unit,
    onHeightChanged: (String) -> Unit,
    onWeightChanged: (String) -> Unit,
    onJobDropDownClicked: () -> Unit,
    onLocationDropDownClicked: () -> Unit,
    onSmokingStatusChanged: (Boolean) -> Unit,
    onSnsActivityChanged: (Boolean) -> Unit,
    onSnsPlatformChange: (Int) -> Unit,
    onAddContactClick: () -> Unit,
    onDeleteContactClick: (Int) -> Unit,
    onContactChange: (Int, Contact) -> Unit,
    onCheckMyProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val isImeVisible = WindowInsets.isImeVisible

    var valueTalks: List<ValueTalkRegisterRO> by remember(state.valueTalks) { mutableStateOf(state.valueTalks) }
    var valuePicks: List<ValuePickRegisterRO> by remember(state.valuePicks) { mutableStateOf(state.valuePicks) }
    var showDialog by remember { mutableStateOf(false) }

    if (state.currentPage == RegisterProfileState.Page.BASIC_PROFILE) {
        BackHandler { showDialog = true }
    } else {
        BackHandler { onBackClick() }
    }

    if (showDialog) {
        ProfileWarningDialog(
            onBackClick = {
                showDialog = false
                onBackClick()
            },
            onContinueClick = { showDialog = false },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .addFocusCleaner(focusManager)
            .blur(isBlur = showDialog)
    ) {
        Box(modifier = Modifier.height(60.dp)) {
            PieceSubBackTopBar(
                title = "",
                onBackClick = onBackClick,
                isShowBackButton = state.shouldShowBackButton,
                modifier = Modifier.padding(horizontal = 20.dp),
            )

            if (state.shouldShowIndicator) {
                PiecePageIndicator(
                    currentStep = state.currentPage.ordinal + 1,
                    totalSteps = RegisterProfileState.Page.entries.size - 1,
                    modifier = Modifier
                        .padding(horizontal = 77.5.dp)
                        .align(Alignment.Center)
                )
            }
        }

        PiecePageTransitionAnimation(
            targetState = state.currentPage,
            modifier = Modifier.weight(1f),
        ) {
            when (it) {
                RegisterProfileState.Page.BASIC_PROFILE -> BasicProfilePage(
                    state = state,
                    onProfileImageChanged = onProfileImageChanged,
                    onNickNameChanged = onNickNameChanged,
                    onDescribeMySelfChanged = onDescribeMySelfChanged,
                    onBirthdateChanged = onBirthdateChanged,
                    onLocationDropDownClicked = onLocationDropDownClicked,
                    onHeightChanged = onHeightChanged,
                    onWeightChanged = onWeightChanged,
                    onJobDropDownClicked = onJobDropDownClicked,
                    onSmokingStatusChanged = onSmokingStatusChanged,
                    onSnsActivityChanged = onSnsActivityChanged,
                    onDuplicationCheckClick = onDuplicationCheckClick,
                    onContactChange = onContactChange,
                    onSnsPlatformChange = onSnsPlatformChange,
                    onAddContactClick = onAddContactClick,
                    onDeleteClick = onDeleteContactClick,
                )

                RegisterProfileState.Page.VALUE_PICK -> ValuePickPage(
                    valuePicks = valuePicks,
                    onValuePickContentChange = { updatedValuePicks ->
                        valuePicks = updatedValuePicks
                    },
                )

                RegisterProfileState.Page.VALUE_TALK -> ValueTalkPage(
                    valueTalks = valueTalks,
                    onValueTalkContentChange = { updatedValueTalks ->
                        valueTalks = updatedValueTalks
                    },
                )

                RegisterProfileState.Page.AI_LOADING -> AiLoadingPage()
                RegisterProfileState.Page.COMPLETE -> CompletePage(
                    userRole = state.userRole,
                    onHomeClick = onHomeClick
                )
            }
        }

        if (!isImeVisible && state.currentPage != RegisterProfileState.Page.AI_LOADING) {
            PieceSolidButton(
                label = when (state.currentPage) {
                    RegisterProfileState.Page.COMPLETE -> stringResource(R.string.check_my_profile)
                    RegisterProfileState.Page.VALUE_TALK ->
                        if (state.userRole == UserRole.PENDING) stringResource(R.string.edit_profile)
                        else stringResource(R.string.generate_profile)

                    else -> stringResource(R.string.next)
                },
                onClick = {
                    when (state.currentPage) {
                        RegisterProfileState.Page.COMPLETE -> onCheckMyProfileClick()
                        else -> onSaveClick(
                            state.copy(
                                valueTalks = valueTalks,
                                valuePicks = valuePicks,
                            )
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 10.dp),
            )
        }
    }

    TrackScreenViewEvent(
        key = state.currentPage,
        screenName = when (state.currentPage) {
            RegisterProfileState.Page.BASIC_PROFILE -> "basic_info_main"
            RegisterProfileState.Page.VALUE_TALK -> "value_talk_input"
            RegisterProfileState.Page.VALUE_PICK -> "value_pick_input"
            RegisterProfileState.Page.AI_LOADING -> "profile_ai_loading"
            RegisterProfileState.Page.COMPLETE -> "profile_complete"
        }
    )
}

@Preview
@Composable
private fun PreviewRegisterProfileScreen() {
    PieceTheme {
        RegisterProfileScreen(
            state = RegisterProfileState(),
            onNickNameChanged = {},
            onProfileImageChanged = {},
            onDescribeMySelfChanged = {},
            onBirthdateChanged = {},
            onHeightChanged = {},
            onWeightChanged = {},
            onJobDropDownClicked = {},
            onLocationDropDownClicked = {},
            onSmokingStatusChanged = {},
            onSnsActivityChanged = {},
            onSaveClick = { },
            onBackClick = { },
            onDuplicationCheckClick = { },
            onSnsPlatformChange = {},
            onAddContactClick = {},
            onDeleteContactClick = {},
            onContactChange = { _, _ -> },
            modifier = Modifier.background(PieceTheme.colors.white),
            onHomeClick = {},
            onCheckMyProfileClick = {},
        )
    }
}
