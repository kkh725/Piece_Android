package com.puzzle.store.ui.card

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.puzzle.common.ui.clickable
import com.puzzle.designsystem.R
import com.puzzle.designsystem.foundation.PieceTheme

@Composable
internal fun StoreCard(
    onClick: () -> Unit,
    isOnSale: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(PieceTheme.colors.white)
            .clickable { onClick() }
            .padding(start = 16.dp, end = 20.dp, top = 16.dp, bottom = 16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Image(
                painter = painterResource(R.drawable.ic_puzzle),
                contentDescription = null,
                modifier = Modifier.padding(end = 6.dp)
            )

            Text(
                text = "30 퍼즐",
                style = PieceTheme.typography.bodyMR,
                color = PieceTheme.colors.black,
            )

            Spacer(modifier = Modifier.weight(1f))

            if (isOnSale) {
                Text(
                    text = "5%",
                    style = PieceTheme.typography.bodyMSB,
                    color = PieceTheme.colors.subDefault,
                    modifier = Modifier.padding(end = 4.dp),
                )
            }

            Text(
                text = "57,000원",
                style = PieceTheme.typography.bodyMR,
                color = PieceTheme.colors.black,
            )
        }

        if (isOnSale) {
            Text(
                text = "59,700",
                style = PieceTheme.typography.bodySR,
                color = PieceTheme.colors.dark3,
                textDecoration = TextDecoration.LineThrough,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

@Preview
@Composable
private fun PreviewStoreCard() {
    PieceTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(PieceTheme.colors.light3)
                .padding(20.dp),
        ) {
            StoreCard(
                onClick = {},
                isOnSale = true,
            )

            StoreCard(
                onClick = {},
                isOnSale = false,
            )
        }
    }
}
