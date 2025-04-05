package com.puzzle.profile.ui.bottomsheet

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.common.ui.addFocusCleaner
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceBottomSheetHeader
import com.puzzle.designsystem.component.PieceBottomSheetListItemDefault
import com.puzzle.designsystem.component.PieceSolidButton
import com.puzzle.profile.ui.Location

@Composable
internal fun LocationBottomSheet(
    selectedLocation: String,
    updateSelectLocation: (String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    var tempSelectedLocation by remember(selectedLocation) { mutableStateOf(selectedLocation) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .addFocusCleaner(focusManager)
            .pointerInput(Unit) {}
            .padding(horizontal = 20.dp)
            .imePadding(),
    ) {
        PieceBottomSheetHeader(
            title = stringResource(R.string.basicinfocard_location),
            subTitle = stringResource(R.string.basicinfocard_location_hint),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 400.dp)
                .padding(top = 12.dp)
                .verticalScroll(scrollState),
        ) {
            Location.entries.forEach { location ->
                PieceBottomSheetListItemDefault(
                    label = location.displayName,
                    checked = location.displayName == tempSelectedLocation,
                    onChecked = { tempSelectedLocation = location.displayName },
                )
            }
        }

        PieceSolidButton(
            label = stringResource(R.string.apply),
            onClick = { updateSelectLocation(tempSelectedLocation) },
            enabled = (tempSelectedLocation.isNotEmpty()),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 10.dp),
        )
    }

    TrackScreenViewEvent(screenName = "basic_info_region_bottonsheet")
}
