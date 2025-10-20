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
    name: String,
    price: String,
    isOnSale: Boolean,
    modifier: Modifier = Modifier,
    originPrice: String? = null,
    salePercent: Int? = null,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(PieceTheme.colors.white)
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
                text = name,
                style = PieceTheme.typography.bodyMR,
                color = PieceTheme.colors.black,
            )

            Spacer(modifier = Modifier.weight(1f))

            if (isOnSale) {
                Text(
                    text = "${salePercent}%",
                    style = PieceTheme.typography.bodyMSB,
                    color = PieceTheme.colors.subDefault,
                    modifier = Modifier.padding(end = 4.dp),
                )
            }

            Text(
                text = "${price}원",
                style = PieceTheme.typography.bodyMR,
                color = PieceTheme.colors.black,
            )
        }

        if (isOnSale) {
            Text(
                text = originPrice.toString(),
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
                name = "30 퍼즐",
                price = "57,000",
                isOnSale = true,
                originPrice = "59,000",
                salePercent = 5,
            )

            StoreCard(
                name = "30 퍼즐",
                price = "57,000",
                isOnSale = false,
            )
        }
    }
}
