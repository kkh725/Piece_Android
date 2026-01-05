package com.puzzle.profile.graph.register.page

import android.Manifest.permission.READ_EXTERNAL_STORAGE
import android.Manifest.permission.READ_MEDIA_IMAGES
import android.Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
import android.os.Build.VERSION.SDK_INT
import android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.canhub.cropper.CropImageView
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.puzzle.common.ui.PieceVisibleAnimation
import com.puzzle.common.ui.addFocusCleaner
import com.puzzle.common.ui.animateScrollWhenFocus
import com.puzzle.common.ui.clickable
import com.puzzle.common.ui.throttledClickable
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceChip
import com.puzzle.designsystem.component.PieceImage
import com.puzzle.designsystem.component.PieceSolidButton
import com.puzzle.designsystem.component.PieceTextInputDefault
import com.puzzle.designsystem.component.PieceTextInputDropDown
import com.puzzle.designsystem.component.PieceTextInputSnsDropDown
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.model.profile.ContactType
import com.puzzle.profile.graph.register.contract.RegisterProfileState
import com.puzzle.profile.ui.InputState
import com.puzzle.profile.ui.NickNameGuide
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun BasicProfilePage(
    state: RegisterProfileState,
    onProfileImageChanged: (String) -> Unit,
    onNickNameChanged: (String) -> Unit,
    onDescribeMySelfChanged: (String) -> Unit,
    onBirthdateChanged: (String) -> Unit,
    onLocationDropDownClicked: () -> Unit,
    onHeightChanged: (String) -> Unit,
    onWeightChanged: (String) -> Unit,
    onJobDropDownClicked: () -> Unit,
    onSmokingStatusChanged: (Boolean) -> Unit,
    onSnsActivityChanged: (Boolean) -> Unit,
    onDuplicationCheckClick: () -> Unit,
    onContactChange: (Int, Contact) -> Unit,
    onSnsPlatformChange: (Int) -> Unit,
    onDeleteClick: (Int) -> Unit,
    onAddContactClick: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .verticalScroll(scrollState)
            .addFocusCleaner(focusManager)
            .imePadding()
    ) {
        Text(
            text = stringResource(R.string.basic_profile_page_header),
            style = PieceTheme.typography.headingLSB,
            color = PieceTheme.colors.black,
            modifier = Modifier.padding(top = 20.dp),
        )

        Text(
            text = stringResource(R.string.basic_profile_page_sub_header),
            style = PieceTheme.typography.bodySM,
            color = PieceTheme.colors.dark3,
            modifier = Modifier.padding(top = 12.dp),
        )

        PhotoContent(
            profileImageUri = state.imageUrl,
            profileImageUriInputState = state.imageUrlInputState,
            onProfileImageChanged = onProfileImageChanged,
            modifier = Modifier.padding(top = 40.dp),
        )

        NickNameContent(
            scrollState = scrollState,
            nickName = state.nickname,
            nickNameGuide = state.nickNameGuide,
            isCheckingButtonAvailable = state.isCheckingButtonEnabled,
            onNickNameChanged = onNickNameChanged,
            onDuplicationCheckClick = onDuplicationCheckClick,
        )

        SelfDescriptionContent(
            scrollState = scrollState,
            description = state.description,
            descriptionInputState = state.descriptionInputState,
            onDescribeMySelfChanged = onDescribeMySelfChanged,
        )

        BirthdateContent(
            scrollState = scrollState,
            birthdate = state.birthdate,
            birthdateInputState = state.birthdateInputState,
            onBirthdateChanged = onBirthdateChanged,
        )

        LocationContent(
            location = state.location,
            locationInputState = state.locationInputState,
            onLocationDropDownClicked = {
                focusManager.clearFocus()
                onLocationDropDownClicked()
            },
        )

        HeightContent(
            scrollState = scrollState,
            height = state.height,
            heightInputState = state.heightInputState,
            onHeightChanged = onHeightChanged,
        )

        WeightContent(
            scrollState = scrollState,
            weight = state.weight,
            weightInputState = state.weightInputState,
            onWeightChanged = onWeightChanged,
        )

        JobContent(
            job = state.job,
            jobInputState = state.jobInputState,
            onJobDropDownClicked = {
                focusManager.clearFocus()
                onJobDropDownClicked()
            },
        )

        SmokeContent(
            isSmoke = state.isSmoke,
            isSmokeInputState = state.isSmokeInputState,
            onSmokingStatusChanged = onSmokingStatusChanged,
        )

        SnsActivityContent(
            isSnsActive = state.isSnsActive,
            isSnsActiveInputState = state.isSnsActiveInputState,
            onSnsActivityChanged = onSnsActivityChanged,
        )

        SnsPlatformContent(
            scrollState = scrollState,
            contacts = state.contacts,
            contactsInputState = state.contactsInputState,
            onContactChange = onContactChange,
            onSnsPlatformChange = {
                focusManager.clearFocus()
                onSnsPlatformChange(it)
            },
            onDeleteClick = {
                focusManager.clearFocus()
                onDeleteClick(it)
            },
            onAddContactClick = {
                focusManager.clearFocus()
                onAddContactClick()
            },
        )
    }
}


@Composable
private fun SnsPlatformContent(
    contacts: List<Contact>,
    scrollState: ScrollState,
    contactsInputState: InputState,
    onContactChange: (Int, Contact) -> Unit,
    onSnsPlatformChange: (Int) -> Unit,
    onDeleteClick: (Int) -> Unit,
    onAddContactClick: () -> Unit,
) {
    val isSaveFailed: Boolean = (contactsInputState == InputState.WARNING)
    val scope = rememberCoroutineScope()
    var previousContacts = remember { contacts }

    LaunchedEffect(contacts) {
        if (contacts.size > previousContacts.size) {
            scrollState.animateScrollTo(Int.MAX_VALUE)
        }

        previousContacts = contacts
    }

    SectionTitle(title = stringResource(R.string.basic_profile_contact_header))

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
            onDropDownClick = { onSnsPlatformChange(idx) },
            onDeleteClick = { onDeleteClick(idx) },
            keyboardType = if (contact.type == ContactType.PHONE_NUMBER) KeyboardType.Phone
            else KeyboardType.Text,
            isMandatory = (idx == 0),
            modifier = Modifier
                .padding(top = 8.dp)
                .onFocusChanged {
                    if (it.isFocused) {
                        scope.launch {
                            delay(300L)
                            scrollState.animateScrollTo(Int.MAX_VALUE)
                        }
                    }
                }
        )
    }

    PieceVisibleAnimation(
        visible = contacts.size < 4,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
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

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 16.dp, bottom = 60.dp)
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
}

@Composable
private fun SnsActivityContent(
    isSnsActive: Boolean?,
    isSnsActiveInputState: InputState,
    onSnsActivityChanged: (Boolean) -> Unit,
) {
    val isSaveFailed: Boolean =
        (isSnsActiveInputState == InputState.WARNING && isSnsActive == null)

    SectionTitle(title = stringResource(R.string.basic_profile_sns_activity_header))

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 8.dp),
    ) {
        PieceChip(
            label = stringResource(R.string.basic_profile_sns_activity_active),
            selected = isSnsActive ?: false,
            onChipClicked = { onSnsActivityChanged(true) },
            enabled = true,
            modifier = Modifier.weight(1f),
        )

        PieceChip(
            label = stringResource(R.string.basic_profile_sns_activity_inactive),
            selected = isSnsActive?.not() ?: false,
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
) {
    val isSaveFailed: Boolean = (isSmokeInputState == InputState.WARNING && isSmoke == null)

    SectionTitle(title = stringResource(R.string.basic_profile_issmoking_header))

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 8.dp),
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
) {
    val isSaveFailed: Boolean = (jobInputState == InputState.WARNING && job.isBlank())

    SectionTitle(title = stringResource(R.string.basic_profile_job_header))

    PieceTextInputDropDown(
        value = job,
        onDropDownClick = onJobDropDownClicked,
        modifier = Modifier.padding(top = 8.dp),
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
        onValueChange = { weight ->
            if (weight.isDigitsOnly() && weight.length <= 3) {
                onWeightChanged(weight)
            }
        },
        rightComponent = {
            Text(
                text = stringResource(R.string.basic_profile_weight_unit),
                style = PieceTheme.typography.bodySM,
                color = PieceTheme.colors.dark3,
            )
        },
        modifier = Modifier
            .padding(top = 8.dp)
            .animateScrollWhenFocus(
                scrollState = scrollState,
                verticalWeightPx = with(density) { -200.dp.roundToPx() },
            ),
    )

    PieceVisibleAnimation(visible = weightInputState == InputState.WARNING) {
        Text(
            text = when {
                weight.isBlank() -> "필수 항목을 입력해 주세요."
                else -> "숫자가 정확한 지 확인해 주세요"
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

    SectionTitle(title = stringResource(R.string.basic_profile_height_header))

    PieceTextInputDefault(
        value = height,
        keyboardType = KeyboardType.Number,
        onValueChange = { height ->
            if (height.isDigitsOnly() && height.length <= 3) {
                onHeightChanged(height)
            }
        },
        rightComponent = {
            Text(
                text = stringResource(R.string.basic_profile_height_unit),
                style = PieceTheme.typography.bodySM,
                color = PieceTheme.colors.dark3,
            )
        },
        modifier = Modifier
            .padding(top = 8.dp)
            .animateScrollWhenFocus(
                scrollState = scrollState,
                verticalWeightPx = with(density) { -200.dp.roundToPx() },
            ),
    )

    PieceVisibleAnimation(visible = heightInputState == InputState.WARNING) {
        Text(
            text = when {
                height.isBlank() -> "필수 항목을 입력해 주세요."
                else -> "숫자가 정확한 지 확인해 주세요"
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
) {
    val isSaveFailed: Boolean = (locationInputState == InputState.WARNING && location.isBlank())

    SectionTitle(title = stringResource(R.string.basic_profile_region))

    PieceTextInputDropDown(
        value = location,
        onDropDownClick = onLocationDropDownClicked,
        modifier = Modifier.padding(top = 8.dp),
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
    onBirthdateChanged: (String) -> Unit,
) {
    val isSaveFailed: Boolean = (birthdateInputState == InputState.WARNING)
    var isInputFocused by remember { mutableStateOf(false) }
    val isGuideMessageVisible = (isInputFocused || birthdate.isNotBlank() || isSaveFailed)
    val density = LocalDensity.current

    SectionTitle(title = stringResource(R.string.basic_profile_birthday))

    PieceTextInputDefault(
        value = birthdate,
        hint = stringResource(R.string.basic_profile_birthday_guide),
        keyboardType = KeyboardType.Number,
        onValueChange = { if (it.length <= 8) onBirthdateChanged(it) },
        rightComponent = {
            if (birthdate.isNotBlank()) {
                Image(
                    painter = painterResource(R.drawable.ic_delete_circle),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(20.dp)
                        .clickable { onBirthdateChanged("") },
                )
            }
        },
        modifier = Modifier
            .padding(top = 8.dp)
            .onFocusChanged { isInputFocused = it.isFocused }
            .animateScrollWhenFocus(
                scrollState = scrollState,
                verticalWeightPx = with(density) { -200.dp.roundToPx() },
            ),
    )

    PieceVisibleAnimation(visible = isGuideMessageVisible) {
        Text(
            text = if (isSaveFailed && birthdate.isBlank()) {
                "필수 항목을 입력해 주세요."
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
) {
    val isSaveFailed: Boolean = (descriptionInputState == InputState.WARNING)
    var isInputFocused by remember { mutableStateOf(false) }
    val isGuidanceVisible: Boolean = isInputFocused || description.isNotBlank() || isSaveFailed
    val density = LocalDensity.current

    SectionTitle(title = stringResource(R.string.basic_profile_self_description_header))

    PieceTextInputDefault(
        value = description,
        hint = stringResource(R.string.basic_profile_self_description_guide),
        keyboardType = KeyboardType.Text,
        onValueChange = onDescribeMySelfChanged,
        limit = 20,
        rightComponent = {
            if (description.isNotBlank()) {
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
        modifier = Modifier
            .padding(top = 8.dp)
            .onFocusChanged { isInputFocused = it.isFocused }
            .animateScrollWhenFocus(
                scrollState = scrollState,
                verticalWeightPx = with(density) { -200.dp.roundToPx() },
            ),
    )

    PieceVisibleAnimation(visible = isGuidanceVisible) {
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
                    append("/" + stringResource(R.string.basic_profile_self_description_limit))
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
        modifier = Modifier.padding(top = 8.dp),
    ) {
        PieceTextInputDefault(
            value = nickName,
            hint = stringResource(R.string.basic_profile_nickname_length_guide),
            keyboardType = KeyboardType.Text,
            onValueChange = onNickNameChanged,
            limit = 6,
            rightComponent = {
                if (nickName.isNotBlank()) {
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
                    append("/" + stringResource(R.string.basic_profile_nickname_length_limit))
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
    profileImageUriInputState: InputState,
    onProfileImageChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
    profileImageUri: String? = null,
) {
    val isSaveFailed: Boolean =
        profileImageUriInputState == InputState.WARNING && profileImageUri == null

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

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier.throttledClickable(throttleTime = 2000L) {
                if (hasGalleryPermission) {
                    singlePhotoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                } else {
                    galleryPermissions.launchMultiplePermissionRequest()
                }
            },
        ) {
            PieceImage(
                model = profileImageUri,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .size(120.dp)
                    .then(
                        if (profileImageUri != null) Modifier.background(PieceTheme.colors.black)
                        else Modifier
                    )
            )

            Image(
                painter = if (isSaveFailed) {
                    painterResource(R.drawable.ic_photo_error)
                } else {
                    if (profileImageUri != null) painterResource(R.drawable.ic_edit)
                    else painterResource(R.drawable.ic_plus_circle)
                },
                contentDescription = null,
                modifier = Modifier.align(Alignment.BottomEnd)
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
private fun BasicProfilePagePreview() {
    PieceTheme {
        BasicProfilePage(
            state = RegisterProfileState(),
            onNickNameChanged = {},
            onProfileImageChanged = {},
            onDescribeMySelfChanged = {},
            onBirthdateChanged = {},
            onLocationDropDownClicked = {},
            onHeightChanged = {},
            onWeightChanged = {},
            onJobDropDownClicked = {},
            onSmokingStatusChanged = {},
            onSnsActivityChanged = {},
            onDeleteClick = {},
            onContactChange = { _, _ -> },
            onSnsPlatformChange = {},
            onDuplicationCheckClick = {},
            onAddContactClick = {}
        )
    }
}
