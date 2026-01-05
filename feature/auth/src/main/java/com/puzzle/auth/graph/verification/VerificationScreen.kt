package com.puzzle.auth.graph.verification

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puzzle.auth.graph.verification.contract.VerificationIntent
import com.puzzle.auth.graph.verification.contract.VerificationState
import com.puzzle.auth.graph.verification.contract.VerificationState.AuthCodeStatus
import com.puzzle.auth.graph.verification.dialog.AlreadyRegisteredPhoneDialog
import com.puzzle.common.ui.addFocusCleaner
import com.puzzle.common.ui.clickable
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceSolidButton
import com.puzzle.designsystem.component.PieceSubCloseTopBar
import com.puzzle.designsystem.component.PieceTextInputDefault
import com.puzzle.designsystem.foundation.PieceTheme

@Composable
internal fun VerificationRoute(
    viewModel: VerificationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        viewModel.stopTimer()
    }

    VerificationScreen(
        state = state,
        onRequestAuthCodeClick = { phoneNumber ->
            viewModel.onIntent(VerificationIntent.OnRequestAuthCodeClick(phoneNumber))
        },
        onVerifyClick = { phoneNumber, code ->
            viewModel.onIntent(
                VerificationIntent.OnVerifyClick(
                    phoneNumber = phoneNumber,
                    code = code,
                )
            )
        },
        onBackClick = { viewModel.onIntent(VerificationIntent.OnBackClick) },
        onNextClick = { viewModel.onIntent(VerificationIntent.OnNextClick) },
        onAlreadyRegisteredConfirmClick = { viewModel.onIntent(VerificationIntent.OnAlreadyRegisteredConfirmClick) },
    )
}

@Composable
private fun VerificationScreen(
    state: VerificationState,
    onRequestAuthCodeClick: (String) -> Unit,
    onVerifyClick: (String, String) -> Unit,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit,
    onAlreadyRegisteredConfirmClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    val density = LocalDensity.current
    val imeBottom = WindowInsets.ime.getBottom(density)

    var phoneNumber by rememberSaveable { mutableStateOf("") }
    var authCode by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(state.authCodeTrigger) {
        if (state.authCodeTrigger != null) {
            focusManager.moveFocus(FocusDirection.Down)
        }
    }

    LaunchedEffect(imeBottom, state.isAuthCodeRequested) {
        if (imeBottom > 0 && state.isAuthCodeRequested) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    if (state.duplicateOAuthProvider != null) {
        AlreadyRegisteredPhoneDialog(
            oAuthProvider = state.duplicateOAuthProvider,
            onConfirmButtonClick = onAlreadyRegisteredConfirmClick,
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PieceTheme.colors.white)
            .addFocusCleaner(focusManager)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .imePadding()
        ) {
            PieceSubCloseTopBar(
                title = "",
                contentColor = PieceTheme.colors.black,
                onCloseClick = onBackClick,
                closeButtonEnabled = false,
                modifier = Modifier.fillMaxWidth(),
            )

            VerificationHeader(modifier = Modifier.padding(top = 20.dp))

            PhoneNumberBody(
                phoneNumber = phoneNumber,
                isValidPhoneNumber = state.isValidPhoneNumber,
                isAuthCodeRequested = state.isAuthCodeRequested,
                isAuthCodeVerified = state.authCodeStatus == AuthCodeStatus.VERIFIED,
                onPhoneNumberChanged = { phoneNumber = it },
                onRequestAuthCodeClick = onRequestAuthCodeClick,
                onClearClick = { phoneNumber = "" },
                modifier = Modifier.padding(top = 68.dp)
            )

            if (state.isAuthCodeRequested) {
                AuthCodeBody(
                    authCode = authCode,
                    remainingTimeInSec = state.formattedRemainingTimeInSec,
                    authCodeStatus = state.authCodeStatus,
                    isAuthCodeVerified = state.authCodeStatus == AuthCodeStatus.VERIFIED,
                    onAuthCodeChanged = { authCode = it },
                    onVerifyClick = {
                        keyboardController?.hide()
                        onVerifyClick(phoneNumber, authCode)
                    },
                    modifier = Modifier.padding(top = 32.dp)
                )
            }
        }

        PieceSolidButton(
            label = stringResource(R.string.next),
            onClick = onNextClick,
            enabled = state.authCodeStatus == AuthCodeStatus.VERIFIED,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 10.dp),
        )
    }
}


@Composable
private fun VerificationHeader(
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(top = 20.dp)) {
        Text(
            text = buildAnnotatedString {
                withStyle(style = SpanStyle(color = PieceTheme.colors.primaryDefault)) {
                    append("휴대폰 번호")
                }
                append("로\n인증을 진행해 주세요")
            },
            style = PieceTheme.typography.headingLSB,
            color = PieceTheme.colors.black,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
        )

        Text(
            text = stringResource(R.string.verification_subtitle),
            style = PieceTheme.typography.bodySM,
            color = PieceTheme.colors.dark3,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun AuthCodeBody(
    authCode: String,
    remainingTimeInSec: String,
    isAuthCodeVerified: Boolean,
    authCodeStatus: AuthCodeStatus,
    onAuthCodeChanged: (String) -> Unit,
    onVerifyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var lastDoneTime by remember { mutableLongStateOf(0L) }
    val keyboardController = LocalSoftwareKeyboardController.current

    val authCodeStatusColor = when (authCodeStatus) {
        AuthCodeStatus.INIT -> PieceTheme.colors.dark3
        AuthCodeStatus.VERIFIED, AuthCodeStatus.DUPLICATED -> PieceTheme.colors.primaryDefault
        AuthCodeStatus.INVALID -> PieceTheme.colors.error
        AuthCodeStatus.TIME_EXPIRED -> PieceTheme.colors.error
    }

    val isVerifyButtonEnabled =
        authCodeStatus == AuthCodeStatus.INIT || authCodeStatus == AuthCodeStatus.INVALID

    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.verification_verifiaction_code),
            style = PieceTheme.typography.bodySM,
            color = PieceTheme.colors.dark3,
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
        ) {
            BasicTextField(
                value = authCode,
                onValueChange = onAuthCodeChanged,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                readOnly = isAuthCodeVerified,
                keyboardActions = KeyboardActions(
                    onDone = {
                        val currentTime = System.currentTimeMillis()
                        if (currentTime - lastDoneTime >= 1000L) {
                            keyboardController?.hide()
                            onVerifyClick()
                            lastDoneTime = currentTime
                        }
                    }
                ),
                textStyle = PieceTheme.typography.bodyMM,
                decorationBox = { innerTextField ->
                    Box {
                        innerTextField()

                        Text(
                            text = remainingTimeInSec,
                            style = PieceTheme.typography.bodySM,
                            color = PieceTheme.colors.primaryDefault,
                            modifier = Modifier.align(Alignment.CenterEnd),
                        )
                    }
                },
                modifier = Modifier
                    .height(52.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(PieceTheme.colors.light3)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .weight(1f),
            )

            PieceSolidButton(
                label = stringResource(R.string.confirm),
                onClick = onVerifyClick,
                enabled = isVerifyButtonEnabled,
                contentPadding = PaddingValues(vertical = 14.dp, horizontal = 12.dp),
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Text(
            text = stringResource(authCodeStatus.displayResId),
            style = PieceTheme.typography.bodySM,
            color = authCodeStatusColor,
        )
    }
}

@Composable
private fun PhoneNumberBody(
    phoneNumber: String,
    isAuthCodeRequested: Boolean,
    isValidPhoneNumber: Boolean,
    isAuthCodeVerified: Boolean,
    onPhoneNumberChanged: (String) -> Unit,
    onRequestAuthCodeClick: (String) -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    val requestButtonLabel =
        if (isAuthCodeRequested) stringResource(R.string.verification_resend) else stringResource(R.string.verification_request)

    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.verification_phone_number),
            style = PieceTheme.typography.bodySM,
            color = PieceTheme.colors.dark3,
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            PieceTextInputDefault(
                value = phoneNumber,
                keyboardType = KeyboardType.Phone,
                onDone = {
                    if (phoneNumber.length == 11 && !isAuthCodeVerified) {
                        onRequestAuthCodeClick(phoneNumber)
                    }
                },
                readOnly = isAuthCodeVerified,
                onValueChange = onPhoneNumberChanged,
                rightComponent = {
                    if (phoneNumber.isNotEmpty() && !isAuthCodeVerified) {
                        Image(
                            painter = painterResource(R.drawable.ic_delete_circle),
                            contentDescription = null,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { onClearClick() },
                        )
                    }
                },
                modifier = Modifier
                    .focusRequester(focusRequester)
                    .weight(1f)
            )

            PieceSolidButton(
                label = requestButtonLabel,
                onClick = { onRequestAuthCodeClick(phoneNumber) },
                enabled = phoneNumber.length == 11 && !isAuthCodeVerified,
                contentPadding = PaddingValues(vertical = 14.dp, horizontal = 12.dp),
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Text(
            text = if (!isValidPhoneNumber) {
                stringResource(R.string.verification_invalid_phone_number)
            } else {
                stringResource(id = R.string.verification_phone_number_hint)
            },
            style = PieceTheme.typography.bodySM,
            color = if (!isValidPhoneNumber) {
                PieceTheme.colors.error
            } else {
                PieceTheme.colors.dark3
            },
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Preview
@Composable
private fun PreviewVerificationScreen() {
    PieceTheme {
        VerificationScreen(
            state = VerificationState(
                isAuthCodeRequested = true,
                remainingTimeInSec = 299,
                authCodeStatus = AuthCodeStatus.INIT,
            ),
            onBackClick = {},
            onNextClick = {},
            onAlreadyRegisteredConfirmClick = {},
            onRequestAuthCodeClick = {},
            onVerifyClick = { _, _ -> },
        )
    }
}
