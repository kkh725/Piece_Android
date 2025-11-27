package com.puzzle.matching.graph.main.page

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceSolidButton
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.matching.graph.main.dialog.ProfileRejectDialog

@Composable
internal fun MatchingPendingScreen(
    isImageRejected: Boolean,
    isDescriptionRejected: Boolean,
    onCheckMyProfileClick: () -> Unit,
    onEditProfileClick: () -> Unit,
) {
    if (isImageRejected || isDescriptionRejected) {
        ProfileRejectDialog(
            descriptionComposable = {
                if (isImageRejected) EditPhotoGuideText()
                if (isDescriptionRejected) EditValueTalkGuideText()
            },
            onEditButtonClick = onEditProfileClick,
        )
    }

    Column(modifier = Modifier.semantics { contentDescription = "PendingScreen" }) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(PieceTheme.colors.white.copy(alpha = 0.1f)),
        ) {
            Text(
                text = stringResource(R.string.matching_pending_description),
                style = PieceTheme.typography.bodySM,
                color = PieceTheme.colors.light1,
                modifier = Modifier.padding(vertical = 12.dp),
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(top = 8.dp, bottom = 30.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(PieceTheme.colors.white)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = PieceTheme.colors.primaryDefault)) {
                        append(stringResource(R.string.match_pending_title))
                    }
                    append(stringResource(R.string.match_pending_subtitle))
                },
                style = PieceTheme.typography.headingMSB,
                color = PieceTheme.colors.black,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 20.dp, bottom = 8.dp),
            )

            Text(
                text = stringResource(R.string.matching_pending_subtext),
                style = PieceTheme.typography.bodySM,
                color = PieceTheme.colors.dark3,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 34.dp),
            )

            Image(
                painter = painterResource(R.drawable.ic_user_pending_home),
                contentDescription = null,
                modifier = Modifier
                    .size(260.dp)
                    .padding(bottom = 14.dp),
            )

            Spacer(
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = 20.dp)
            )

            PieceSolidButton(
                label = stringResource(R.string.check_my_profile),
                onClick = onCheckMyProfileClick,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun EditPhotoGuideText() {
    Text(
        text = buildAnnotatedString {
            withStyle(style = SpanStyle(color = PieceTheme.colors.subDefault)) {
                append("얼굴이 잘 보이는 사진")
            }

            append("으로 변경해주세요")
        },
        color = PieceTheme.colors.dark3,
        style = PieceTheme.typography.bodySM,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .background(PieceTheme.colors.light3),
    )
}

@Composable
private fun EditValueTalkGuideText() {
    Text(
        text = buildAnnotatedString {
            append("가치관 talk을 좀 더 ")

            withStyle(style = SpanStyle(color = PieceTheme.colors.subDefault)) {
                append("정성스럽게")
            }

            append(" 써주세요")
        },
        color = PieceTheme.colors.dark3,
        style = PieceTheme.typography.bodySM,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .background(PieceTheme.colors.light3),
    )
}

@Preview
@Composable
private fun PreviewMatchingPendingScreen() {
    PieceTheme {
        MatchingPendingScreen(
            isImageRejected = false,
            isDescriptionRejected = false,
            onCheckMyProfileClick = {},
            onEditProfileClick = {},
        )
    }
}
