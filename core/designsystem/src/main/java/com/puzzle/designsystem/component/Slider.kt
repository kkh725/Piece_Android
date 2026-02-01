package com.puzzle.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.puzzle.designsystem.R
import com.puzzle.designsystem.foundation.PieceTheme
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PieceRangeSlider(
    value: SliderRange,
    onValueChange: (SliderRange) -> Unit,
    valueRange: SliderRange,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    minRangeConstraint: Float = 0f,
    onValueChangeFinished: (() -> Unit)? = null,
    startInteractionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    endInteractionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    valueLabelFormatter: (Float) -> String = { String.format("%.1f", it) },
    minValueLabelFormatter: ((Float) -> String)? = null,
    maxValueLabelFormatter: ((Float) -> String)? = null,
) {
    val primaryColor = PieceTheme.colors.primaryDefault
    val inactiveColor = PieceTheme.colors.light1

    val isStartActive by startInteractionSource.collectIsDraggedAsState()
    val isEndActive by endInteractionSource.collectIsDraggedAsState()

    val isStartMin = value.start.isCloseTo(valueRange.start)
    val isEndMax = value.end.isCloseTo(valueRange.end)

    RangeSlider(
        value = value.start..value.end,
        onValueChange = { range ->
            val newStart = range.start
            val newEnd = range.endInclusive

            if (newEnd - newStart >= minRangeConstraint) {
                onValueChange(SliderRange(newStart, newEnd))
            }
        },
        onValueChangeFinished = onValueChangeFinished,
        valueRange = valueRange.start..valueRange.end,
        steps = steps,
        modifier = modifier.fillMaxWidth(),
        startInteractionSource = startInteractionSource,
        endInteractionSource = endInteractionSource,
        startThumb = {
            PieceRangeSliderThumb(
                isActive = isStartActive,
                value = value.start,
                isSpecialValue = isStartMin,
                specialValueLabelFormatter = minValueLabelFormatter,
                valueLabelFormatter = valueLabelFormatter
            )
        },
        endThumb = {
            PieceRangeSliderThumb(
                isActive = isEndActive,
                value = value.end,
                isSpecialValue = isEndMax,
                specialValueLabelFormatter = maxValueLabelFormatter,
                valueLabelFormatter = valueLabelFormatter
            )
        },
        track = { sliderState ->
            val rangeLen = sliderState.valueRange.endInclusive - sliderState.valueRange.start
            val fractionStart = (sliderState.activeRangeStart - sliderState.valueRange.start) / rangeLen
            val fractionEnd = (sliderState.activeRangeEnd - sliderState.valueRange.start) / rangeLen

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
            ) {
                val width = size.width
                val centerY = center.y
                val trackHeight = 4.dp.toPx()

                drawLine(
                    color = inactiveColor,
                    start = Offset(0f, centerY),
                    end = Offset(width, centerY),
                    strokeWidth = trackHeight,
                    cap = StrokeCap.Round
                )

                drawRect(
                    color = primaryColor,
                    topLeft = Offset(fractionStart * width, centerY - trackHeight / 2),
                    size = Size((fractionEnd - fractionStart) * width, trackHeight)
                )
            }
        }
    )
}

@Composable
fun PieceIntRangeSlider(
    startValue: Int,
    endValue: Int,
    minLimit: Int,
    maxLimit: Int,
    onValueChange: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    minRangeConstraint: Int = 1,
    steps: Int = (maxLimit - minLimit - 1).coerceAtLeast(0),
    onValueChangeFinished: (() -> Unit)? = null,
    minLabelProvider: ((Int) -> String)? = null,
    maxLabelProvider: ((Int) -> String)? = null,
    valueLabelFormatter: (Float) -> String = { it.roundToInt().toString() }
) {
    PieceRangeSlider(
        value = SliderRange(startValue.toFloat(), endValue.toFloat()),
        valueRange = SliderRange(minLimit.toFloat(), maxLimit.toFloat()),
        steps = steps,
        minRangeConstraint = minRangeConstraint.toFloat(),
        onValueChange = { newRange ->
            onValueChange(newRange.start.roundToInt(), newRange.end.roundToInt())
        },
        onValueChangeFinished = onValueChangeFinished,
        modifier = modifier,
        valueLabelFormatter = valueLabelFormatter,
        minValueLabelFormatter = minLabelProvider?.let { { v -> it(v.roundToInt()) } },
        maxValueLabelFormatter = maxLabelProvider?.let { { v -> it(v.roundToInt()) } },
    )
}

@Composable
private fun PieceSliderTooltip(
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                layout(0, 0) {
                    placeable.placeRelative(
                        x = -placeable.width / 2,
                        y = -placeable.height - 20
                    )
                }
            }
    ) {
        Text(
            text = value,
            style = PieceTheme.typography.captionM,
            color = PieceTheme.colors.white,
            modifier = Modifier
                .background(PieceTheme.colors.primaryDefault, RoundedCornerShape(4.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        )

        Icon(
            painter = painterResource(id = R.drawable.ic_ballon_point_down),
            contentDescription = null,
            tint = PieceTheme.colors.primaryDefault,
            modifier = Modifier.size(width = 10.dp, height = 6.dp)
        )
    }
}

@Composable
private fun PieceRangeSliderThumb(
    isActive: Boolean,
    value: Float,
    isSpecialValue: Boolean,
    specialValueLabelFormatter: ((Float) -> String)?,
    valueLabelFormatter: (Float) -> String,
) {
    Box(contentAlignment = Alignment.TopCenter) {
        if (isActive) {
            val label = when {
                isSpecialValue && specialValueLabelFormatter != null ->
                    specialValueLabelFormatter(value)
                else ->
                    valueLabelFormatter(value)
            }
            PieceSliderTooltip(value = label)
        }
        PieceSliderThumb()
    }
}

@Composable
private fun PieceSliderThumb() {
    Box(
        modifier = Modifier
            .size(16.dp)
            .background(color = PieceTheme.colors.primaryDefault, shape = CircleShape)
    )
}

@Preview
@Composable
private fun PieceRangeSliderPreview() {
    PieceTheme {
        var range by remember {
            mutableStateOf(SliderRange(20f, 80f))
        }

        PieceRangeSlider(
            value = range,
            onValueChange = { range = it },
            onValueChangeFinished = {},
            valueRange = SliderRange(0f, 100f),
            modifier = Modifier,
            startInteractionSource = MutableInteractionSource(),
            endInteractionSource = MutableInteractionSource()
        )
    }
}

data class SliderRange(
    val start: Float,
    val end: Float
)

private const val SLIDER_EPSILON = 1e-3f

private fun Float.isCloseTo(other: Float): Boolean =
    kotlin.math.abs(this - other) < SLIDER_EPSILON