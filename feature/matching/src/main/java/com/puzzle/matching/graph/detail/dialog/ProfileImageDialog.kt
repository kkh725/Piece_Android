package com.puzzle.matching.graph.detail.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.puzzle.analytics.LocalAnalyticsHelper
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceImageDialog
import com.puzzle.domain.model.match.MatchStatus

@Composable
internal fun ProfileImageDialog(
    imageUri: String?,
    matchStatus: MatchStatus?,
    entryRoute: String,
    isPuzzleUsed: Boolean = false,
    onDismissRequest: () -> Unit,
    onApproveClick: () -> Unit,
) {
    val analyticsHelper = LocalAnalyticsHelper.current

    PieceImageDialog(
        imageUri = imageUri,
        buttonLabel = stringResource(R.string.accept_matching),
        buttonEnabled = matchStatus != MatchStatus.RESPONDED && matchStatus != MatchStatus.MATCHED,
        onApproveClick = {
            onApproveClick()

            analyticsHelper.trackClickEvent(
                screenName = "match_dialog",
                buttonName = "accept_matching",
            )
        },
        onDismissRequest = onDismissRequest,
        isPuzzleUsed = isPuzzleUsed
    )

    TrackScreenViewEvent(
        screenName = "match_detail_photo",
        params = mapOf("entry_route" to entryRoute),
    )
}