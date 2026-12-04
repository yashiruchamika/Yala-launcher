package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClockAlignment
import com.example.model.ClockStyle
import com.example.ui.theme.LocalWallpaperAdaptiveTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ClockHeader(
    currentTimeMillis: Long,
    clockStyle: ClockStyle,
    alignment: ClockAlignment,
    use24Hour: Boolean,
    showSeconds: Boolean,
    surfaceOpacity: Float,
    modifier: Modifier = Modifier
) {
    if (clockStyle == ClockStyle.HIDDEN) return

    val adaptiveTokens = LocalWallpaperAdaptiveTokens.current
    val date = remember(currentTimeMillis) { Date(currentTimeMillis) }
    val timePattern = remember(use24Hour, showSeconds) {
        when {
            use24Hour && showSeconds -> "HH:mm:ss"
            use24Hour -> "HH:mm"
            showSeconds -> "h:mm:ss"
            else -> "h:mm"
        }
    }
    val timeString = remember(currentTimeMillis, timePattern) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(date)
    }
    val amPmString = remember(currentTimeMillis, use24Hour) {
        if (use24Hour) "" else SimpleDateFormat("a", Locale.getDefault()).format(date)
    }
    val dateString = remember(currentTimeMillis / 60_000L) {
        SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(date)
    }
    val hourString = remember(currentTimeMillis, use24Hour) {
        SimpleDateFormat(if (use24Hour) "HH" else "hh", Locale.getDefault()).format(date)
    }
    val minuteString = remember(currentTimeMillis) {
        SimpleDateFormat("mm", Locale.getDefault()).format(date)
    }

    val horizontalAlignment = if (alignment == ClockAlignment.CENTER) {
        Alignment.CenterHorizontally
    } else {
        Alignment.Start
    }

    val textColor = adaptiveTokens.clockPrimaryText
    val mutedColor = adaptiveTokens.clockSecondaryText

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalAlignment = horizontalAlignment
    ) {
        when (clockStyle) {
            ClockStyle.EDITORIAL -> {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = timeString,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = if (showSeconds) 48.sp else 60.sp,
                            letterSpacing = (-2).sp
                        ),
                        color = textColor
                    )
                    if (amPmString.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = amPmString,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = dateString.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.4.sp),
                    color = mutedColor
                )
            }

            ClockStyle.STACKED -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = hourString,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 54.sp,
                                lineHeight = 50.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = textColor
                        )
                        Text(
                            text = minuteString,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 54.sp,
                                lineHeight = 50.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column {
                        Text(
                            text = dateString,
                            style = MaterialTheme.typography.titleMedium,
                            color = textColor
                        )
                        if (showSeconds || amPmString.isNotEmpty()) {
                            val sub = buildString {
                                if (showSeconds) {
                                    append(SimpleDateFormat(":ss", Locale.getDefault()).format(date))
                                }
                                if (amPmString.isNotEmpty()) {
                                    if (isNotEmpty()) append(" ")
                                    append(amPmString)
                                }
                            }
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.labelMedium,
                                color = mutedColor
                            )
                        }
                    }
                }
            }

            ClockStyle.COMPACT_PILL -> {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = surfaceOpacity * 0.85f),
                    border = BorderStroke(0.75.dp, adaptiveTokens.cardBorderTint)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (amPmString.isNotEmpty()) "$timeString $amPmString" else timeString,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "•",
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = dateString,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            ClockStyle.HIDDEN -> Unit
        }
    }
}
