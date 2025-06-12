package com.puzzle.store.ui.card

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puzzle.common.ui.clickable
import com.puzzle.designsystem.R
import com.puzzle.designsystem.foundation.PieceTheme

@Composable
internal fun PromotionStoreCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(PieceTheme.colors.black)
            .clickable { onClick() },
    ) {
        Image(
            painter = painterResource(R.drawable.ic_promotion_puzzle),
            contentDescription = null,
            modifier = Modifier
                .padding(end = 4.dp)
                .align(Alignment.BottomEnd)
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .padding(start = 20.dp, top = 16.dp)
                .align(Alignment.TopStart)
        ) {
            Text(
                text = "Open Event!",
                style = PieceTheme.typography.branding,
                color = PieceTheme.colors.white,
            )

            Text(
                text = "첫 충전 프로모션",
                style = PieceTheme.typography.captionM,
                color = PieceTheme.colors.white.copy(alpha = 0.6f),
            )
        }

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .padding(end = 20.dp, top = 16.dp)
                .align(Alignment.TopEnd)
        ) {
            Text(
                text = "49,750",
                style = PieceTheme.typography.branding.copy(fontSize = 32.sp),
                color = PieceTheme.colors.white,
            )

            Text(
                text = "원",
                style = PieceTheme.typography.branding.copy(fontSize = 20.sp),
                color = PieceTheme.colors.white,
                modifier = Modifier.padding(bottom = 3.7.dp)
            )
        }

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(28.dp),
            modifier = Modifier
                .padding(start = 20.dp, bottom = 16.dp)
                .align(Alignment.BottomStart)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "50%",
                    style = PieceTheme.typography.bodyMSB,
                    color = PieceTheme.colors.white,
                )

                Text(
                    text = "99,500",
                    style = PieceTheme.typography.captionM,
                    textDecoration = TextDecoration.LineThrough,
                    color = PieceTheme.colors.white.copy(alpha = 0.6f),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "50개",
                    style = PieceTheme.typography.bodyMSB,
                    color = PieceTheme.colors.white,
                )

                Text(
                    text = buildAnnotatedString {
                        append("최대 ")
                        withStyle(
                            SpanStyle(
                                fontWeight = FontWeight.SemiBold,
                                color = PieceTheme.colors.white,
                            )
                        ) {
                            append("25번")
                        }
                        append(" 인연을 만날 수 있어요!")
                    },
                    style = PieceTheme.typography.captionM,
                    color = PieceTheme.colors.white.copy(alpha = 0.6f),
                )
            }
        }
    }
}

@Preview
@Composable
private fun PreviewPromotionCard() {
    PieceTheme {
        PromotionStoreCard(onClick = {})
    }
}
