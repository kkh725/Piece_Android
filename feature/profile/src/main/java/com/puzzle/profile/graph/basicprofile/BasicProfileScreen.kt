package com.puzzle.profile.graph.basicprofile

import android.Manifest.permission.READ_EXTERNAL_STORAGE
import android.Manifest.permission.READ_MEDIA_IMAGES
import android.Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
import android.os.Build.VERSION.SDK_INT
import android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.text.isDigitsOnly
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.canhub.cropper.CropImageView
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.puzzle.common.ui.PieceVisibleAnimation
import com.puzzle.common.ui.addFocusCleaner
import com.puzzle.common.ui.animateScrollWhenFocus
import com.puzzle.common.ui.throttledClickable
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceChip
import com.puzzle.designsystem.component.PieceImage
import com.puzzle.designsystem.component.PieceSolidButton
import com.puzzle.designsystem.component.PieceSubBackTopBar
import com.puzzle.designsystem.component.PieceTextInputDefault
import com.puzzle.designsystem.component.PieceTextInputDropDown
import com.puzzle.designsystem.component.PieceTextInputSnsDropDown
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.model.profile.ContactType
import com.puzzle.profile.graph.basicprofile.contract.BasicProfileIntent
import com.puzzle.profile.graph.basicprofile.contract.BasicProfileState
import com.puzzle.profile.ui.InputState
import com.puzzle.profile.ui.NickNameGuide
import com.puzzle.profile.ui.bottomsheet.ContactBottomSheet
import com.puzzle.profile.ui.bottomsheet.JobBottomSheet
import com.puzzle.profile.ui.bottomsheet.LocationBottomSheet
import com.puzzle.profile.ui.dialog.ConfirmChangeImageDialog
import com.puzzle.profile.ui.dialog.ConfirmExitDialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun BasicProfileRoute(
    viewModel: BasicProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    BasicProfileScreen(
        state = state,
        onSaveClick = { viewModel.onIntent(BasicProfileIntent.SaveBasicProfile) },
        onBackClick = { viewModel.onIntent(BasicProfileIntent.OnBackClick) },
        onNickNameChanged = { viewModel.onIntent(BasicProfileIntent.UpdateNickName(it)) },
        onProfileImageChanged = { viewModel.onIntent(BasicProfileIntent.UpdateProfileImage(it)) },
        onDuplicationCheckClick = { viewModel.onIntent(BasicProfileIntent.CheckNickNameDuplication) },
        onDescribeMySelfChanged = { viewModel.onIntent(BasicProfileIntent.UpdateDescribeMySelf(it)) },
        onBirthdayChanged = { viewModel.onIntent(BasicProfileIntent.UpdateBirthday(it)) },
        onHeightChanged = { viewModel.onIntent(BasicProfileIntent.UpdateHeight(it)) },
        onWeightChanged = { viewModel.onIntent(BasicProfileIntent.UpdateWeight(it)) },
        onSmokingStatusChanged = { viewModel.onIntent(BasicProfileIntent.UpdateSmokingStatus(it)) },
        onSnsActivityChanged = { viewModel.onIntent(BasicProfileIntent.UpdateSnsActivity(it)) },
        onAddContactClick = {
            viewModel.onIntent(
                BasicProfileIntent.ShowBottomSheet {
                    ContactBottomSheet(
                        usingContactType = state.usingSnsPlatforms,
                        isEdit = false,
                        onButtonClicked = {
                            viewModel.onIntent(BasicProfileIntent.AddContact(it))
                        },
                    )
                }
            )
        },
        onSnsPlatformChange = { idx ->
            viewModel.onIntent(
                BasicProfileIntent.ShowBottomSheet {
                    ContactBottomSheet(
                        usingContactType = state.usingSnsPlatforms,
                        nowContactType = state.contacts[idx].type,
                        isEdit = true,
                        onButtonClicked = {
                            viewModel.onIntent(
                                BasicProfileIntent.UpdateContact(
                                    idx, state.contacts[idx].copy(type = it)
                                )
                            )

                            viewModel.onIntent(BasicProfileIntent.HideBottomSheet)
                        },
                    )
                }
            )
        },
        onJobDropDownClicked = {
            viewModel.onIntent(
                BasicProfileIntent.ShowBottomSheet {
                    JobBottomSheet(
                        selectedJob = state.job,
                        updateSelectJob = {
                            viewModel.onIntent(
                                BasicProfileIntent.UpdateJob(it)
                            )
                        },
                    )
                }
            )
        },
        onLocationDropDownClicked = {
            viewModel.onIntent(
                BasicProfileIntent.ShowBottomSheet {
                    LocationBottomSheet(
                        selectedLocation = state.location,
                        updateSelectLocation = {
                            viewModel.onIntent(BasicProfileIntent.UpdateRegion(it))
                        },
                    )
                }
            )
        },
        onDeleteClick = { viewModel.onIntent(BasicProfileIntent.DeleteContact(it)) },
        onContactChange = { idx, contact ->
            viewModel.onIntent(BasicProfileIntent.UpdateContact(idx, contact))
        },
    )
}

@Composable
internal fun BasicProfileScreen(
    state: BasicProfileState,
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    onNickNameChanged: (String) -> Unit,
    onProfileImageChanged: (String) -> Unit,
    onDuplicationCheckClick: () -> Unit,
    onDescribeMySelfChanged: (String) -> Unit,
    onBirthdayChanged: (String) -> Unit,
    onLocationDropDownClicked: () -> Unit,
    onHeightChanged: (String) -> Unit,
    onWeightChanged: (String) -> Unit,
    onJobDropDownClicked: () -> Unit,
    onSmokingStatusChanged: (Boolean) -> Unit,
    onSnsActivityChanged: (Boolean) -> Unit,
    onContactChange: (Int, Contact) -> Unit,
    onSnsPlatformChange: (Int) -> Unit,
    onDeleteClick: (Int) -> Unit,
    onAddContactClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current
    val isSaveButtonEnabled = state.profileScreenState == BasicProfileState.ScreenState.EDITING ||
            state.profileScreenState == BasicProfileState.ScreenState.SAVE_FAILED
    var isShowExitDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = state.profileScreenState == BasicProfileState.ScreenState.EDITING) {
        isShowExitDialog = !isShowExitDialog
    }

    if (isShowExitDialog) {
        ConfirmExitDialog(
            onExitClick = {
                isShowExitDialog = false
                onBackClick()
            },
            onContinueClick = { isShowExitDialog = false },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .addFocusCleaner(focusManager)
            .background(PieceTheme.colors.white)
            .padding(horizontal = 20.dp),
    ) {
        PieceSubBackTopBar(
            title = stringResource(R.string.basic_profile_edit),
            onBackClick = {
                if (state.profileScreenState == BasicProfileState.ScreenState.EDITING) {
                    isShowExitDialog = !isShowExitDialog
                } else {
                    onBackClick()
                }
            },
            rightComponent = {
                Text(
                    text = stringResource(R.string.value_pick_profile_topbar_save),
                    style = PieceTheme.typography.bodyMM,
                    color = if (isSaveButtonEnabled) {
                        PieceTheme.colors.primaryDefault
                    } else {
                        PieceTheme.colors.dark3
                    },
                    modifier = Modifier.throttledClickable(
                        throttleTime = 2000L,
                        enabled = isSaveButtonEnabled
                    ) {
                        onSaveClick()
                        focusManager.clearFocus()
                    },
                )
            },
        )

        Column(
            modifier = Modifier
                .verticalScroll(scrollState)
                .padding(top = 24.dp)
                .imePadding(),
        ) {
            PhotoContent(
                imageUrl = state.imageUrl,
                imageUrlInputState = state.imageUrlInputState,
                pendingImageUrl = state.pendingImageUrl,
                onProfileImageChanged = onProfileImageChanged,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 40.dp),
            )

            NickNameContent(
                scrollState = scrollState,
                nickName = state.nickname,
                nickNameGuide = state.nickNameGuide,
                isCheckingButtonAvailable = state.isCheckingButtonEnabled,
                onNickNameChanged = onNickNameChanged,
                onDuplicationCheckClick = onDuplicationCheckClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            )

            SelfDescriptionContent(
                scrollState = scrollState,
                description = state.description,
                descriptionInputState = state.descriptionInputState,
                onDescribeMySelfChanged = onDescribeMySelfChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            )

            BirthdateContent(
                scrollState = scrollState,
                birthdate = state.birthdate,
                birthdateInputState = state.birthdateInputState,
                onBirthdayChanged = onBirthdayChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            )

            LocationContent(
                location = state.location,
                locationInputState = state.locationInputState,
                onLocationDropDownClicked = onLocationDropDownClicked,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )

            HeightContent(
                scrollState = scrollState,
                height = state.height,
                heightInputState = state.heightInputState,
                onHeightChanged = onHeightChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )

            WeightContent(
                scrollState = scrollState,
                weight = state.weight,
                weightInputState = state.weightInputState,
                onWeightChanged = onWeightChanged,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
            )

            JobContent(
                job = state.job,
                jobInputState = state.jobInputState,
                onJobDropDownClicked = onJobDropDownClicked,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )

            SmokeContent(
                isSmoke = state.isSmoke,
                isSmokeInputState = state.isSmokeInputState,
                onSmokingStatusChanged = onSmokingStatusChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            )

            SnsActivityContent(
                isSnsActive = state.isSnsActive,
                isSnsActiveInputState = state.isSnsActiveInputState,
                onSnsActivityChanged = onSnsActivityChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            )

            SnsPlatformContent(
                scrollState = scrollState,
                contacts = state.contacts,
                contactsInputState = state.contactsInputState,
                screenState = state.profileScreenState,
                onContactChange = onContactChange,
                onSnsPlatformChange = onSnsPlatformChange,
                onDeleteClick = onDeleteClick,
                onAddContactClick = onAddContactClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun ColumnScope.SnsPlatformContent(
    scrollState: ScrollState,
    contacts: List<Contact>,
    contactsInputState: InputState,
    screenState: BasicProfileState.ScreenState,
    onContactChange: (Int, Contact) -> Unit,
    onSnsPlatformChange: (Int) -> Unit,
    onDeleteClick: (Int) -> Unit,
    onAddContactClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSaveFailed: Boolean =
        (screenState == BasicProfileState.ScreenState.SAVE_FAILED && contactsInputState == InputState.WARNING)
    val scope = rememberCoroutineScope()
    var previousContacts = remember { contacts }

    LaunchedEffect(contacts) {
        if (previousContacts.isNotEmpty() && contacts.size > previousContacts.size) {
            scrollState.animateScrollTo(Int.MAX_VALUE)
        }

        previousContacts = contacts
    }


    SectionTitle(title = stringResource(R.string.contact))

    contacts.forEachIndexed { idx, contact ->
        val image = when (contact.type) {
            ContactType.KAKAO_TALK_ID -> R.drawable.ic_sns_kakao
            ContactType.OPEN_CHAT_URL -> R.drawable.ic_sns_openchatting
            ContactType.INSTAGRAM_ID -> R.drawable.ic_sns_instagram
            ContactType.PHONE_NUMBER -> R.drawable.ic_sns_call
            else -> R.drawable.ic_delete_circle // 임시
        }

        PieceTextInputSnsDropDown(
            value = contact.content,
            image = image,
            onValueChange = { onContactChange(idx, contact.copy(content = it)) },
            keyboardType = if (contact.type == ContactType.PHONE_NUMBER) KeyboardType.Phone
            else KeyboardType.Text,
            onDropDownClick = { onSnsPlatformChange(idx) },
            onDeleteClick = { onDeleteClick(idx) },
            isMandatory = (idx == 0),
            modifier = modifier.onFocusChanged {
                if (it.isFocused) {
                    scope.launch {
                        delay(300L)
                        scrollState.animateScrollTo(Int.MAX_VALUE)
                    }
                }
            },
        )
    }

    PieceVisibleAnimation(
        visible = contacts.size < 4,
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (isSaveFailed) {
            Text(
                text = stringResource(R.string.basic_profile_required_field),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = PieceTheme.typography.bodySM,
                color = PieceTheme.colors.error,
                modifier = Modifier.padding(top = 8.dp),
            )
        } else {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 16.dp)
                    .clickable { onAddContactClick() },
            ) {
                Text(
                    text = stringResource(R.string.basic_profile_contact_add),
                    style = PieceTheme.typography.bodyMSB,
                    color = PieceTheme.colors.primaryDefault,
                )

                Image(
                    painter = painterResource(R.drawable.ic_plus),
                    contentDescription = null,
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(40.dp))
}

@Composable
private fun SnsActivityContent(
    isSnsActive: Boolean?,
    isSnsActiveInputState: InputState,
    onSnsActivityChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSaveFailed: Boolean =
        (isSnsActiveInputState == InputState.WARNING && isSnsActive == null)

    SectionTitle(title = stringResource(R.string.basic_profile_sns_activity_header))

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        PieceChip(
            label = stringResource(R.string.basic_profile_sns_activity_active),
            selected = isSnsActive == true,
            onChipClicked = { onSnsActivityChanged(true) },
            enabled = true,
            modifier = Modifier.weight(1f),
        )

        PieceChip(
            label = stringResource(R.string.basic_profile_sns_activity_inactive),
            selected = isSnsActive == false,
            onChipClicked = { onSnsActivityChanged(false) },
            enabled = true,
            modifier = Modifier.weight(1f),
        )
    }

    PieceVisibleAnimation(
        visible = isSaveFailed,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = stringResource(R.string.basic_profile_required_field),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = PieceTheme.typography.bodySM,
            color = PieceTheme.colors.error,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun SmokeContent(
    isSmoke: Boolean?,
    isSmokeInputState: InputState,
    onSmokingStatusChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSaveFailed: Boolean = (isSmokeInputState == InputState.WARNING && isSmoke == null)

    SectionTitle(title = stringResource(R.string.basicinfocard_smokingStatus))

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        PieceChip(
            label = stringResource(R.string.basic_profile_issmoking_smoking),
            selected = isSmoke == true,
            onChipClicked = { onSmokingStatusChanged(true) },
            modifier = Modifier.weight(1f),
        )

        PieceChip(
            label = stringResource(R.string.basic_profile_issmoking_not_smoking),
            selected = isSmoke == false,
            onChipClicked = { onSmokingStatusChanged(false) },
            modifier = Modifier.weight(1f),
        )
    }

    PieceVisibleAnimation(visible = isSaveFailed) {
        Text(
            text = stringResource(R.string.basic_profile_required_field),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = PieceTheme.typography.bodySM,
            color = PieceTheme.colors.error,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun JobContent(
    job: String,
    jobInputState: InputState,
    onJobDropDownClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSaveFailed: Boolean = (jobInputState == InputState.WARNING && job.isEmpty())

    SectionTitle(title = stringResource(R.string.basic_profile_job_header))

    PieceTextInputDropDown(
        value = job,
        onDropDownClick = onJobDropDownClicked,
        modifier = modifier
    )

    PieceVisibleAnimation(visible = isSaveFailed) {
        if (isSaveFailed) {
            Text(
                text = stringResource(R.string.basic_profile_required_field),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = PieceTheme.typography.bodySM,
                color = PieceTheme.colors.error,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun WeightContent(
    scrollState: ScrollState,
    weight: String,
    weightInputState: InputState,
    onWeightChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current

    SectionTitle(title = stringResource(R.string.basic_profile_weight_header))

    PieceTextInputDefault(
        value = weight,
        keyboardType = KeyboardType.Number,
        onValueChange = {
            if (it.isDigitsOnly() && it.length <= 3) {
                onWeightChanged(it)
            }
        },
        rightComponent = {
            Text(
                text = stringResource(R.string.basic_profile_weight_unit),
                style = PieceTheme.typography.bodySM,
                color = PieceTheme.colors.dark3,
            )
        },
        modifier = modifier.animateScrollWhenFocus(
            scrollState = scrollState,
            verticalWeightPx = with(density) { -200.dp.roundToPx() },
        ),
    )

    PieceVisibleAnimation(visible = weightInputState == InputState.WARNING) {
        Text(
            text = when {
                weight.isBlank() -> stringResource(R.string.basic_profile_required_field)
                else -> stringResource(R.string.basic_profile_number_validation_check)
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = PieceTheme.typography.bodySM,
            color = PieceTheme.colors.error,
            modifier = modifier,
        )
    }
}

@Composable
private fun HeightContent(
    scrollState: ScrollState,
    height: String,
    heightInputState: InputState,
    onHeightChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current

    SectionTitle(title = stringResource(R.string.basicinfocard_height))

    PieceTextInputDefault(
        value = height,
        keyboardType = KeyboardType.Number,
        onValueChange = {
            if (it.isDigitsOnly() && it.length <= 3) {
                onHeightChanged(it)
            }
        },
        rightComponent = {
            Text(
                text = stringResource(R.string.basic_profile_height_unit),
                style = PieceTheme.typography.bodySM,
                color = PieceTheme.colors.dark3,
            )
        },
        modifier = modifier.animateScrollWhenFocus(
            scrollState = scrollState,
            verticalWeightPx = with(density) { -200.dp.roundToPx() },
        ),
    )

    PieceVisibleAnimation(visible = heightInputState == InputState.WARNING) {
        Text(
            text = when {
                height.isBlank() -> stringResource(R.string.basic_profile_required_field)
                else -> stringResource(R.string.basic_profile_number_validation_check)
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = PieceTheme.typography.bodySM,
            color = PieceTheme.colors.error,
            modifier = modifier,
        )
    }
}

@Composable
private fun LocationContent(
    location: String,
    locationInputState: InputState,
    onLocationDropDownClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSaveFailed: Boolean = (locationInputState == InputState.WARNING && location.isBlank())

    SectionTitle(title = stringResource(R.string.basic_profile_region))

    PieceTextInputDropDown(
        value = location,
        onDropDownClick = onLocationDropDownClicked,
        modifier = modifier,
    )

    PieceVisibleAnimation(visible = isSaveFailed) {
        Text(
            text = stringResource(R.string.basic_profile_required_field),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = PieceTheme.typography.bodySM,
            color = PieceTheme.colors.error,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun BirthdateContent(
    scrollState: ScrollState,
    birthdate: String,
    birthdateInputState: InputState,
    onBirthdayChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val isSaveFailed: Boolean = birthdateInputState == InputState.WARNING
    var isInputFocused by remember { mutableStateOf(false) }
    val isGuideMessageVisible = isInputFocused || birthdate.isNotBlank() || isSaveFailed

    SectionTitle(title = stringResource(R.string.basic_profile_birthday))

    PieceTextInputDefault(
        value = birthdate,
        hint = stringResource(R.string.basic_profile_birthday_guide),
        keyboardType = KeyboardType.Number,
        onValueChange = { if (it.length <= 8) onBirthdayChanged(it) },
        rightComponent = {
            if (birthdate.isNotEmpty()) {
                Image(
                    painter = painterResource(R.drawable.ic_delete_circle),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(20.dp)
                        .clickable { onBirthdayChanged("") },
                )
            }
        },
        modifier = modifier
            .onFocusChanged { isInputFocused = it.isFocused }
            .animateScrollWhenFocus(
                scrollState = scrollState,
                verticalWeightPx = with(density) { -200.dp.roundToPx() },
            ),
    )

    PieceVisibleAnimation(visible = isGuideMessageVisible) {
        Text(
            text = if (isSaveFailed && birthdate.isBlank()) {
                stringResource(R.string.basic_profile_required_field)
            } else {
                stringResource(R.string.basic_profile_birthday_guide)
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = PieceTheme.typography.bodySM,
            color = if (isSaveFailed) {
                PieceTheme.colors.error
            } else {
                PieceTheme.colors.dark3
            },
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun SelfDescriptionContent(
    scrollState: ScrollState,
    description: String,
    descriptionInputState: InputState,
    onDescribeMySelfChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val isSaveFailed: Boolean = descriptionInputState == InputState.WARNING
    var isInputFocused by remember { mutableStateOf(false) }
    val isGuidanceVisibe: Boolean = isInputFocused || description.isNotBlank() || isSaveFailed

    SectionTitle(title = stringResource(R.string.basic_profile_self_description_header))

    PieceTextInputDefault(
        value = description,
        hint = stringResource(R.string.basic_profile_self_description_guide),
        keyboardType = KeyboardType.Text,
        onValueChange = onDescribeMySelfChanged,
        limit = 20,
        rightComponent = {
            if (description.isNotEmpty()) {
                Image(
                    painter = painterResource(R.drawable.ic_delete_circle),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(20.dp)
                        .clickable { onDescribeMySelfChanged("") },
                )
            }
        },
        modifier = modifier
            .onFocusChanged { isInputFocused = it.isFocused }
            .animateScrollWhenFocus(
                scrollState = scrollState,
                verticalWeightPx = with(density) { -200.dp.roundToPx() },
            ),
    )

    PieceVisibleAnimation(visible = isGuidanceVisibe) {
        Row(
            modifier = Modifier
                .padding(top = 8.dp)
                .fillMaxWidth(),
        ) {
            Text(
                text = if (isSaveFailed) {
                    stringResource(R.string.basic_profile_required_field)
                } else {
                    stringResource(R.string.basic_profile_self_description_guide)
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = PieceTheme.typography.bodySM,
                color = if (isSaveFailed) {
                    PieceTheme.colors.error
                } else {
                    PieceTheme.colors.dark3
                },
                modifier = Modifier.weight(1f),
            )

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = PieceTheme.colors.primaryDefault)) {
                        append(description.length.toString())
                    }
                    append("/20")
                },
                maxLines = 1,
                style = PieceTheme.typography.bodySM,
                color = PieceTheme.colors.dark3,
                modifier = Modifier.padding(start = 5.dp),
            )
        }
    }
}

@Composable
private fun NickNameContent(
    scrollState: ScrollState,
    nickName: String,
    nickNameGuide: NickNameGuide,
    isCheckingButtonAvailable: Boolean,
    onDuplicationCheckClick: () -> Unit,
    onNickNameChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    var isInputFocused by remember { mutableStateOf(false) }
    val isGuideMessageVisible: Boolean = isInputFocused ||
            nickName.isNotBlank() ||
            nickNameGuide.inputState == InputState.WARNING

    val textColor = when (nickNameGuide.inputState) {
        InputState.DEFAULT ->
            if (nickNameGuide == NickNameGuide.AVAILABLE) {
                PieceTheme.colors.primaryDefault
            } else {
                PieceTheme.colors.dark3
            }

        InputState.WARNING -> PieceTheme.colors.error
    }

    SectionTitle(title = stringResource(R.string.basic_profile_nickname_header))

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        PieceTextInputDefault(
            value = nickName,
            hint = stringResource(R.string.basic_profile_nickname_length_guide),
            keyboardType = KeyboardType.Text,
            onValueChange = onNickNameChanged,
            limit = 6,
            rightComponent = {
                if (nickName.isNotEmpty()) {
                    Image(
                        painter = painterResource(R.drawable.ic_delete_circle),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(20.dp)
                            .clickable { onNickNameChanged("") }
                    )
                }
            },
            modifier = Modifier
                .weight(1f)
                .onFocusChanged { isInputFocused = it.isFocused }
                .animateScrollWhenFocus(
                    scrollState = scrollState,
                    verticalWeightPx = with(density) { 28.dp.roundToPx() }),
        )

        PieceSolidButton(
            label = stringResource(R.string.basic_profile_nickname_duplication_check),
            onClick = {
                onDuplicationCheckClick()
                focusManager.clearFocus()
            },
            enabled = isCheckingButtonAvailable,
            modifier = Modifier.padding(start = 8.dp),
        )
    }

    PieceVisibleAnimation(visible = isGuideMessageVisible) {
        Row(
            modifier = Modifier
                .padding(top = 8.dp)
                .fillMaxWidth(),
        ) {
            Text(
                text = stringResource(nickNameGuide.guideMessageId),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = PieceTheme.typography.bodySM,
                color = textColor,
                modifier = Modifier.weight(1f),
            )

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = PieceTheme.colors.primaryDefault)) {
                        append(nickName.length.toString())
                    }
                    append("/6")
                },
                maxLines = 1,
                style = PieceTheme.typography.bodySM,
                color = PieceTheme.colors.dark3,
                modifier = Modifier.padding(start = 5.dp),
            )
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
private fun PhotoContent(
    imageUrl: String,
    imageUrlInputState: InputState,
    pendingImageUrl: String?,
    onProfileImageChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSaveFailed: Boolean = imageUrlInputState == InputState.WARNING && imageUrl.isEmpty()
    val galleryPermissions = rememberMultiplePermissionsState(
        listOfNotNull(
            if (SDK_INT < 33) READ_EXTERNAL_STORAGE else READ_MEDIA_IMAGES,
            if (SDK_INT >= UPSIDE_DOWN_CAKE) READ_MEDIA_VISUAL_USER_SELECTED else null
        )
    )
    val hasGalleryPermission = galleryPermissions.allPermissionsGranted

    val imageCropLauncher = rememberLauncherForActivityResult(CropImageContract()) { result ->
        if (result.isSuccessful) {
            val imageUri = result.uriContent
            if (imageUri != null) onProfileImageChanged(imageUri.toString())
        }
    }

    val singlePhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                val cropImageOptions = CropImageOptions().apply {
                    activityBackgroundColor = R.color.black
                    cropMenuCropButtonTitle = "저장"
                    guidelines = CropImageView.Guidelines.ON_TOUCH
                    aspectRatioX = 1
                    aspectRatioY = 1
                    fixAspectRatio = true
                }

                val cropOptions = CropImageContractOptions(
                    uri = uri,
                    cropImageOptions = cropImageOptions
                )

                imageCropLauncher.launch(cropOptions)
            }
        }
    )

    var isShowConfirmImageDialog by remember { mutableStateOf(false) }
    if (isShowConfirmImageDialog) {
        ConfirmChangeImageDialog(
            onExitClick = { isShowConfirmImageDialog = false },
            onEditClick = {
                isShowConfirmImageDialog = false

                if (hasGalleryPermission) {
                    singlePhotoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                } else {
                    galleryPermissions.launchMultiplePermissionRequest()
                }
            },
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .throttledClickable(
                    throttleTime = 2000L,
                    enabled = pendingImageUrl == null,
                ) { isShowConfirmImageDialog = true }
                .clip(RoundedCornerShape(20.dp)),
        ) {
            PieceImage(
                model = pendingImageUrl ?: imageUrl.ifEmpty { R.drawable.ic_profile_default },
                modifier = Modifier
                    .size(120.dp)
                    .then(
                        if (imageUrl.isNotEmpty()) Modifier.background(PieceTheme.colors.black)
                        else Modifier
                    )
            )

            if (pendingImageUrl != null) {
                Spacer(
                    modifier = Modifier
                        .size(120.dp)
                        .background(PieceTheme.colors.black.copy(alpha = 0.5f)),
                )

                Text(
                    text = "심사중",
                    style = PieceTheme.typography.headingSSB,
                    color = PieceTheme.colors.white,
                    modifier = Modifier.align(Alignment.Center),
                )
            }

            Image(
                painter = if (isSaveFailed) {
                    painterResource(R.drawable.ic_photo_error)
                } else if (pendingImageUrl != null) {
                    painterResource(R.drawable.ic_pending_image)
                } else {
                    painterResource(R.drawable.ic_edit)
                },
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp),
            )
        }

        Text(
            text = stringResource(R.string.profile_photo_hint),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = PieceTheme.typography.bodySM,
            color = PieceTheme.colors.dark3,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = PieceTheme.typography.bodySM,
        color = PieceTheme.colors.dark3,
        modifier = Modifier.padding(top = 32.dp),
    )
}

@Preview
@Composable
private fun BasicProfilePreview() {
    PieceTheme {
        BasicProfileScreen(
            state = BasicProfileState(),
            onDuplicationCheckClick = {},
            onSaveClick = {},
            onBackClick = {},
            onNickNameChanged = {},
            onDescribeMySelfChanged = {},
            onBirthdayChanged = {},
            onLocationDropDownClicked = {},
            onHeightChanged = {},
            onWeightChanged = {},
            onJobDropDownClicked = {},
            onSmokingStatusChanged = {},
            onSnsPlatformChange = {},
            onContactChange = { _, _ -> },
            onSnsActivityChanged = {},
            onDeleteClick = {},
            onAddContactClick = {},
            onProfileImageChanged = {},
        )
    }
}
