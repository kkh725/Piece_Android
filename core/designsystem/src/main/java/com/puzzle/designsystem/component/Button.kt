package com.puzzle.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.puzzle.designsystem.R
import com.puzzle.designsystem.foundation.PieceTheme

@Composable
fun PieceSolidButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(vertical = 14.dp),
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PieceTheme.colors.primaryDefault,
            contentColor = PieceTheme.colors.white,
            disabledContainerColor = PieceTheme.colors.light1,
            disabledContentColor = PieceTheme.colors.white,
        ),
        contentPadding = contentPadding,
        modifier = modifier
            .height(52.dp)
            .widthIn(min = 100.dp),
    ) {
        Text(
            text = label,
            style = PieceTheme.typography.bodyMSB,
        )
    }
}

@Composable
fun PieceOutlinedButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(vertical = 14.dp),
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(8.dp),
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        border = BorderStroke(width = 1.dp, color = PieceTheme.colors.primaryDefault),
        colors = ButtonDefaults.buttonColors(
            containerColor = PieceTheme.colors.white,
            contentColor = PieceTheme.colors.primaryDefault,
            disabledContainerColor = PieceTheme.colors.light1,
            disabledContentColor = PieceTheme.colors.primaryDefault,
        ),
        contentPadding = contentPadding,
        modifier = modifier
            .heightIn(min = 52.dp)
            .widthIn(min = 100.dp),
    ) {
        Text(
            text = label,
            style = PieceTheme.typography.bodyMSB,
        )
    }
}

@Composable
fun PieceSubButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PieceTheme.colors.primaryLight,
            contentColor = PieceTheme.colors.primaryDefault,
            disabledContainerColor = PieceTheme.colors.light3,
            disabledContentColor = PieceTheme.colors.dark2,
        ),
        modifier = modifier
            .heightIn(min = 52.dp)
            .widthIn(min = 100.dp),
    ) {
        Text(
            text = label,
            textAlign = TextAlign.Center,
            style = PieceTheme.typography.bodyMSB,
        )
    }
}

@Composable
fun PieceIconButton(
    label: String,
    @DrawableRes imageId: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = PieceTheme.colors.primaryDefault,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = PieceTheme.colors.white,
            disabledContainerColor = PieceTheme.colors.light1,
            disabledContentColor = PieceTheme.colors.white,
        ),
        modifier = modifier
            .height(52.dp)
            .widthIn(min = 100.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(imageId),
                contentDescription = null,
                modifier = Modifier.size(32.dp),
            )

            Text(
                text = label,
                style = PieceTheme.typography.bodyMSB,
            )
        }
    }
}

@Composable
fun PieceLoginButton(
    label: String,
    @DrawableRes imageId: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    border: BorderStroke? = null,
    containerColor: Color = PieceTheme.colors.primaryDefault,
    labelColor: Color = PieceTheme.colors.black
) {
    var lastClickTime by remember { mutableLongStateOf(0L) }

    Button(
        onClick = {
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastClickTime >= 2000L) {
                onClick()
                lastClickTime = currentTime
            }
        },
        enabled = enabled,
        shape = RoundedCornerShape(8.dp),
        border = border,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = PieceTheme.colors.white,
            disabledContainerColor = PieceTheme.colors.light1,
            disabledContentColor = PieceTheme.colors.white,
        ),
        modifier = modifier
            .height(52.dp)
            .widthIn(min = 100.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(imageId),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )

            Text(
                text = label,
                style = PieceTheme.typography.bodyMSB,
                color = labelColor,
            )
        }
    }
}

@Composable
fun PieceRoundingSolidButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(46.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PieceTheme.colors.primaryDefault,
            contentColor = PieceTheme.colors.white,
            disabledContainerColor = PieceTheme.colors.light1,
            disabledContentColor = PieceTheme.colors.white,
        ),
        modifier = modifier.height(52.dp),
        contentPadding = PaddingValues(
            horizontal = 29.5.dp,
            vertical = 14.dp,
        )
    ) {
        Text(
            text = label,
            style = PieceTheme.typography.bodyMSB,
        )
    }
}

@Composable
fun PieceRoundingOutlinedButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(46.dp),
        border = BorderStroke(width = 1.dp, color = PieceTheme.colors.primaryDefault),
        colors = ButtonDefaults.buttonColors(
            containerColor = PieceTheme.colors.white,
            contentColor = PieceTheme.colors.primaryDefault,
            disabledContainerColor = PieceTheme.colors.light1,
            disabledContentColor = PieceTheme.colors.primaryDefault,
        ),
        modifier = modifier
            .height(52.dp)
            .widthIn(min = 100.dp),
    ) {
        Text(
            text = label,
            style = PieceTheme.typography.bodyMSB,
        )
    }
}

@Composable
fun PieceTopShadowFab(
    onClick: () -> Unit,
    iconResId: Int,
    modifier: Modifier = Modifier,
    containerColor: Color = PieceTheme.colors.white,
    shadowAlpha: Float = 0.1f,
) {
    val fabDp = 80.dp
    val totalBoxSize = (80 + 6).dp // 그림자를 그릴 여유 공간 6.dp를 추가

    Box(
        modifier = modifier
            .offset(y = 80.dp)
            .size(totalBoxSize)
            .drawBehind {
                val fabRadius = size.minDimension / 2
                val shadowRadius = fabRadius * 2.2f
                val center = Offset(size.width / 2, size.height / 2)

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = shadowAlpha),
                            Color.Transparent
                        ),
                        center = center,
                        radius = shadowRadius
                    )
                )

                drawRect(
                    color = Color.White,
                    topLeft = Offset(0f, size.height - 61.dp.toPx()),
                    size = Size(size.width, 61.dp.toPx())
                )
            },
        contentAlignment = Alignment.Center
    ) {
        FloatingActionButton(
            onClick = onClick,
            containerColor = containerColor,
            shape = CircleShape,
            elevation = FloatingActionButtonDefaults.elevation(0.dp),
        ) {
            Image(
                painter = painterResource(id = iconResId),
                contentDescription = null,
                modifier = Modifier.size(fabDp)
            )
        }
    }
}

@Preview
@Composable
private fun PreviewPieceSolidButton() {
    PieceTheme {
        PieceSolidButton(
            label = "Label",
            onClick = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun PreviewPieceOutlinedButton() {
    PieceTheme {
        PieceOutlinedButton(
            label = "Label",
            onClick = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun PreviewPieceSubButton() {
    PieceTheme {
        PieceSubButton(
            label = "Label",
            onClick = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun PreviewPieceDisabledButton() {
    PieceTheme {
        PieceSolidButton(
            label = "Label",
            onClick = {},
            enabled = false,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun PreviewPieceIconButton() {
    PieceTheme {
        PieceIconButton(
            label = "Label",
            imageId = R.drawable.ic_alarm,
            onClick = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun PreviewPieceRoundingSolidButton() {
    PieceTheme {
        PieceRoundingSolidButton(
            label = "Label",
            onClick = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun PreviewPieceRoundingOutlinedButton() {
    PieceTheme {
        PieceRoundingOutlinedButton(
            label = "Label",
            onClick = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun PreviewPieceLoginButton() {
    PieceTheme {
        PieceLoginButton(
            label = "Label",
            imageId = R.drawable.ic_alarm,
            onClick = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        )
    }
}
