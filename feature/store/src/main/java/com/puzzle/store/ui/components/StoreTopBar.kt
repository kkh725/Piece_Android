package com.puzzle.store.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.puzzle.common.ui.clickable
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PiecePuzzleTopBar
import com.puzzle.designsystem.foundation.PieceTheme

@Composable
internal fun StoreTopBar(
    count: Int,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PiecePuzzleTopBar(
        count = count,
        chipColor = PieceTheme.colors.white,
        contentColor = PieceTheme.colors.black,
        isShowPlus = false,
        leftComponent = {
            Image(
                painter = painterResource(R.drawable.ic_arrow_left),
                contentDescription = "뒤로 가기 버튼",
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(32.dp)
                    .clickable(onClick = onBackClick)
            )
        },
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
internal fun StoreTopBarLoading(onBackClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(PieceTheme.colors.light3)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_arrow_left),
            contentDescription = "뒤로 가기 버튼",
            modifier = Modifier
                .size(32.dp)
                .clickable { onBackClick() }
        )

        Spacer(
            modifier = Modifier
                .width(80.dp)
                .height(39.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(PieceTheme.colors.white)
        )
    }
}

@Preview
@Composable
private fun PreviewStoreTopBar() {
    PieceTheme {
        StoreTopBar(
            count = 5,
            onBackClick = { },
            modifier = Modifier.fillMaxWidth()
        )
    }
}