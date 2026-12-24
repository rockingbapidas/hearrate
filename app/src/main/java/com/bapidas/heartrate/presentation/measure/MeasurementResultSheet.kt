package com.bapidas.heartrate.presentation.measure

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bapidas.heartrate.R
import com.bapidas.heartrate.domain.model.HeartRateInsight
import com.bapidas.heartrate.domain.model.HeartRateInsightSource
import com.bapidas.heartrate.presentation.theme.HeartRateTheme
import com.bapidas.heartrate.presentation.theme.Orange

private val SheetSurface = Color(0xFF230B35)
private val CardSurface = Color(0xFF311248)
private val SubtleBorder = Color(0x33FFFFFF)
private val MutedText = Color(0xB3FFFFFF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeasurementResultSheet(
    bpm: String,
    insightState: InsightUiState,
    onSave: () -> Unit,
    onDiscard: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDiscard,
        sheetState = sheetState,
        containerColor = SheetSurface,
        contentColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        MeasurementResultSheetContent(
            bpm = bpm,
            insightState = insightState,
            onSave = onSave,
            onDiscard = onDiscard
        )
    }
}

@Composable
internal fun MeasurementResultSheetContent(
    bpm: String,
    insightState: InsightUiState,
    onSave: () -> Unit,
    onDiscard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val readyInsight = (insightState as? InsightUiState.Ready)?.insight
    val zoneColor = zoneAccentColor(readyInsight?.zoneLabel)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 24.dp)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Measurement Complete",
            color = MutedText,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Hero BPM circle
        Box(
            modifier = Modifier
                .size(148.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            zoneColor.copy(alpha = 0.28f),
                            zoneColor.copy(alpha = 0.06f)
                        )
                    )
                )
                .border(2.dp, zoneColor.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.hearts),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "BPM",
                        color = MutedText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = bpm,
                    color = Color.White,
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Zone + Source badges
        if (readyInsight != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    label = readyInsight.zoneLabel,
                    backgroundColor = zoneColor.copy(alpha = 0.22f),
                    contentColor = zoneColor
                )
                StatusPill(
                    label = sourceLabel(readyInsight.source),
                    backgroundColor = Color.White.copy(alpha = 0.10f),
                    contentColor = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // AI Insight Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SubtleBorder, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            color = CardSurface
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "On-Device Analysis",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                when (insightState) {
                    InsightUiState.Idle,
                    InsightUiState.Loading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Orange,
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = "Analyzing your reading locally...",
                                color = MutedText,
                                fontSize = 14.sp
                            )
                        }
                    }

                    is InsightUiState.Ready -> {
                        Text(
                            text = insightState.insight.summary,
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 14.sp,
                            lineHeight = 21.sp
                        )

                        if (insightState.insight.tips.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Tips",
                                    color = Orange,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                insightState.insight.tips.forEach { tip ->
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 7.dp)
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(Orange)
                                        )
                                        Text(
                                            text = tip,
                                            color = MutedText,
                                            fontSize = 13.sp,
                                            lineHeight = 19.sp
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = insightState.insight.disclaimer,
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            textAlign = TextAlign.Start
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Primary actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onDiscard,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
            ) {
                Text(text = "DISCARD", fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = onSave,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Orange)
            ) {
                Text(text = "SAVE", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun StatusPill(
    label: String,
    backgroundColor: Color,
    contentColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(backgroundColor)
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            color = contentColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun zoneAccentColor(zoneLabel: String?): Color = when (zoneLabel) {
    "Low" -> Color(0xFF64B5F6)
    "Resting Normal" -> Color(0xFF4ADE80)
    "Slightly Elevated" -> Color(0xFFFFB74D)
    "Elevated" -> Color(0xFFFF6B6B)
    else -> Orange
}

private fun sourceLabel(source: HeartRateInsightSource): String = when (source) {
    HeartRateInsightSource.GEMINI_NANO -> "Gemini Nano"
    HeartRateInsightSource.LOCAL_SLM -> "Local SLM"
    HeartRateInsightSource.OFFLINE_GUIDE -> "Offline Guide"
}

@Preview(name = "Result Sheet — Ready")
@Composable
private fun MeasurementResultSheetReadyPreview() {
    HeartRateTheme {
        Surface(color = SheetSurface) {
            MeasurementResultSheetContent(
                bpm = "074",
                insightState = InsightUiState.Ready(
                    HeartRateInsight(
                        zoneLabel = "Resting Normal",
                        summary = "Your reading of 74 BPM falls within the typical 60–100 BPM adult resting range and is consistent with your recent average of 72 BPM.",
                        tips = listOf(
                            "Track readings around the same time each day to establish your personal baseline.",
                            "Stay hydrated and maintain consistent sleep to support steady resting rates."
                        ),
                        source = HeartRateInsightSource.GEMINI_NANO,
                        disclaimer = "Informational only — camera PPG is not a medical device and cannot diagnose conditions."
                    )
                ),
                onSave = {},
                onDiscard = {}
            )
        }
    }
}

@Preview(name = "Result Sheet — Loading")
@Composable
private fun MeasurementResultSheetLoadingPreview() {
    HeartRateTheme {
        Surface(color = SheetSurface) {
            MeasurementResultSheetContent(
                bpm = "074",
                insightState = InsightUiState.Loading,
                onSave = {},
                onDiscard = {}
            )
        }
    }
}
