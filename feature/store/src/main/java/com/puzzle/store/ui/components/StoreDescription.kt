package com.puzzle.store.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.puzzle.common.ui.clickable
import com.puzzle.designsystem.R
import com.puzzle.designsystem.foundation.PieceTheme

@Composable
internal fun StoreDescription(
    onInquiryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        DescriptionText(
            descriptionContent = {
                Text(
                    text = stringResource(R.string.store_description_1),
                    style = PieceTheme.typography.bodySR,
                    color = PieceTheme.colors.dark2,
                )
            },
        )

        DescriptionText(
            descriptionContent = {
                Text(
                    text = stringResource(R.string.store_description_2),
                    style = PieceTheme.typography.bodySR,
                    color = PieceTheme.colors.dark2,
                )
            },
        )

        DescriptionText(
            descriptionContent = {
                FlowRow(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.store_description_3),
                        style = PieceTheme.typography.bodySR,
                        color = PieceTheme.colors.dark2
                    )

                    Text(
                        text = stringResource(R.string.store_description_4),
                        style = PieceTheme.typography.bodySR,
                        textDecoration = TextDecoration.Underline,
                        color = PieceTheme.colors.dark2,
                        modifier = Modifier.clickable { onInquiryClick() },
                    )

                    Text(
                        text = stringResource(R.string.store_description_5),
                        style = PieceTheme.typography.bodySR,
                        color = PieceTheme.colors.dark2
                    )
                }
            }
        )
    }
}


@Composable
private fun DescriptionText(
    descriptionContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier,
    ) {
        Spacer(
            modifier = Modifier
                .padding(vertical = 8.dp)
                .size(2.dp)
                .clip(CircleShape)
                .background(PieceTheme.colors.dark2),
        )

        descriptionContent()
    }
}

@Preview
@Composable
private fun PreviewStoreDescription() {
    PieceTheme {
        StoreDescription(
            onInquiryClick = {  },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
    }
}