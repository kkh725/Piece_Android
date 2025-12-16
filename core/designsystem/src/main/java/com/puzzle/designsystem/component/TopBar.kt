package com.puzzle.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.puzzle.common.ui.clickable
import com.puzzle.designsystem.R
import com.puzzle.designsystem.foundation.PieceTheme

@Composable
fun PieceMainTopBar(
    title: String,
    titleColor: Color,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
    rightComponent: @Composable () -> Unit = {},
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp),
    ) {
        Text(
            text = title,
            style = textStyle,
            color = titleColor,
        )

        Spacer(modifier = Modifier.weight(1f))

        rightComponent()
    }
}

@Composable
fun PieceSubBackTopBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    isShowBackButton: Boolean = true,
    rightComponent: @Composable () -> Unit = { Spacer(modifier = Modifier.size(32.dp)) },
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp),
    ) {
        if (isShowBackButton) {
            Image(
                painter = painterResource(R.drawable.ic_arrow_left),
                contentDescription = "뒤로가기 버튼",
                modifier = Modifier
                    .size(32.dp)
                    .clickable { onBackClick() }
            )
        }

        Text(
            text = title,
            style = PieceTheme.typography.headingSSB,
            color = PieceTheme.colors.black,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )

        rightComponent()
    }
}

@Composable
fun PieceSubCloseTopBar(
    title: String,
    contentColor: Color,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
    closeButtonEnabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp),
    ) {
        Text(
            text = title,
            style = PieceTheme.typography.headingSSB,
            color = contentColor,
            modifier = Modifier.align(Alignment.Center),
        )

        if (closeButtonEnabled) {
            Image(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = "닫기 버튼",
                colorFilter = ColorFilter.tint(contentColor),
                modifier = Modifier
                    .size(32.dp)
                    .clickable { onCloseClick() }
                    .align(Alignment.CenterEnd),
            )
        }
    }
}

@Composable
fun PiecePuzzleTopBar(
    count: Int,
    chipColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    isShowPlus: Boolean = true,
    leftComponent: @Composable () -> Unit = {},
    rightComponent: @Composable () -> Unit = {},
    onStoreClick: () -> Unit = {},
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .clickable(isShowPlus) { onStoreClick() },
    ) {
        leftComponent()

        val endPadding = if (isShowPlus) 8.dp else 16.dp
        Row(
            horizontalArrangement = Arrangement.spacedBy(
                space = 4.dp,
                alignment = Alignment.CenterHorizontally
            ),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(chipColor)
                .padding(start = 12.dp, end = endPadding, top = 8.dp, bottom = 8.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_puzzle),
                contentDescription = null,
                colorFilter = ColorFilter.tint(contentColor),
                modifier = Modifier.size(24.dp),
            )

            Text(
                text = count.toString(),
                style = PieceTheme.typography.headingSSB,
                color = contentColor,
            )

            if (isShowPlus) {
                Image(
                    painter = painterResource(R.drawable.ic_plus),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(PieceTheme.colors.dark3),
                    modifier = Modifier.padding(start = 4.dp),
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        rightComponent()
    }
}

@Composable
fun PieceTimerWithCloseTopBar(
    title: String,
    remainTime: String,
    contentColor: Color,
    closeButtonEnabled: Boolean,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp),
    ) {
        if (remainTime.isNotEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.5.dp),
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_clock),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(PieceTheme.colors.error)
                )
                Text(
                    text = remainTime,
                    style = PieceTheme.typography.bodySM,
                    color = PieceTheme.colors.error,
                )
            }
        }

        Text(
            text = title,
            style = PieceTheme.typography.headingSSB,
            color = contentColor,
            modifier = Modifier.align(Alignment.Center),
        )

        if (closeButtonEnabled) {
            Image(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = "닫기 버튼",
                colorFilter = ColorFilter.tint(contentColor),
                modifier = Modifier
                    .size(32.dp)
                    .clickable { onCloseClick() }
                    .align(Alignment.CenterEnd),
            )
        }
    }
}

@Preview
@Composable
fun PreviewPieceMainTopBar() {
    PieceTheme {
        PieceMainTopBar(
            title = "Feature Name",
            titleColor = PieceTheme.colors.black,
            textStyle = PieceTheme.typography.branding,
            rightComponent = { },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp)
                .background(PieceTheme.colors.white),
        )
    }
}

@Preview
@Composable
fun PreviewPieceMainTopBarWithRightComponent() {
    PieceTheme {
        PieceMainTopBar(
            title = "Feature Name",
            titleColor = PieceTheme.colors.black,
            textStyle = PieceTheme.typography.branding,
            rightComponent = {
                Image(
                    painter = painterResource(R.drawable.ic_alarm),
                    contentDescription = "오른쪽 버튼",
                    colorFilter = ColorFilter.tint(PieceTheme.colors.black),
                    modifier = Modifier.size(32.dp),
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp)
                .background(PieceTheme.colors.white),
        )
    }
}

@Preview
@Composable
fun PreviewPieceMainTopBarWithRightComponent2() {
    PieceTheme {
        PieceTimerWithCloseTopBar(
            remainTime = "01:01",
            title = "title",
            onCloseClick = {},
            contentColor = PieceTheme.colors.black,
            closeButtonEnabled = true,
            modifier = Modifier
                .padding(vertical = 20.dp)
                .background(PieceTheme.colors.white)
        )
    }
}

@Preview
@Composable
fun PreviewPieceSubBackTopBar() {
    PieceTheme {
        PieceSubBackTopBar(
            title = "Page Name",
            onBackClick = { },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp)
                .background(PieceTheme.colors.white),
        )
    }
}

@Preview
@Composable
fun PreviewPieceSubCloseTopBar() {
    PieceTheme {
        PieceSubCloseTopBar(
            title = "Page Name",
            contentColor = PieceTheme.colors.black,
            onCloseClick = { },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp)
                .background(PieceTheme.colors.white),
        )
    }
}

@Preview
@Composable
fun PreviewPiecePuzzleTopBar() {
    PieceTheme {
        PiecePuzzleTopBar(
            count = 22,
            chipColor = PieceTheme.colors.white.copy(alpha = 0.1f),
            contentColor = PieceTheme.colors.black,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp)
                .background(PieceTheme.colors.white),
        )
    }
}
