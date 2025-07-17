package com.puzzle.setting.graph.withdraw.bottomsheet

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceBottomSheetHeader
import com.puzzle.designsystem.component.PieceBottomSheetListItemDefault
import com.puzzle.designsystem.component.PieceSolidButton
import com.puzzle.setting.graph.withdraw.contract.PartnerFoundMethod

@Composable
internal fun PartnerFoundWayBottomSheet(
    onButtonClicked: (PartnerFoundMethod) -> Unit,
) {
    var selected by remember { mutableStateOf<PartnerFoundMethod?>(null) }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {}
            .padding(horizontal = 20.dp),
    ) {
        PieceBottomSheetHeader(
            title = stringResource(R.string.withdraw_found_partner_header),
            subTitle = stringResource(R.string.withdraw_found_partner_subtitle),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 400.dp)
                .padding(top = 12.dp)
                .verticalScroll(scrollState),
        ) {
            PartnerFoundMethod.entries.forEach { method ->
                PieceBottomSheetListItemDefault(
                    label = stringResource(method.stringRes),
                    checked = selected == method,
                    onChecked = { selected = method },
                )
            }
        }

        PieceSolidButton(
            label = stringResource(R.string.next),
            onClick = { selected?.let { onButtonClicked(it) } },
            enabled = selected != null,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 10.dp),
        )
    }

    TrackScreenViewEvent(screenName = "withdrawal_found_partner_bottonsheet")
}
