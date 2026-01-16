package com.puzzle.presentation.maintenance

import android.app.Activity
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceDialog
import com.puzzle.designsystem.component.PieceDialogDefaultTop
import com.puzzle.designsystem.component.PieceSolidButton
import com.puzzle.designsystem.foundation.PieceTheme

@Composable
internal fun MaintenanceDialog(maintenancePeriodString: String) {

    val context = LocalContext.current
    val activity = context as? Activity

    PieceDialog(
        onDismissRequest = {},
        dialogTop = {
            PieceDialogDefaultTop(
                title = stringResource(id = R.string.maintenance_title),
                subText = stringResource(id = R.string.maintenance_subtext),
                description = buildAnnotatedString {
                    append(stringResource(id = R.string.maintenance_description_prefix))
                    append(" ")
                    withStyle(
                        style = SpanStyle(color = PieceTheme.colors.subDefault)
                    ) {
                        append(maintenancePeriodString)
                    }
                }
            )
        },
        dialogBottom = {
            PieceSolidButton(
                label = stringResource(id = R.string.maintenance_label),
                onClick = {
                    activity?.finishAffinity()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp, top = 12.dp),
            )
        }
    )
}