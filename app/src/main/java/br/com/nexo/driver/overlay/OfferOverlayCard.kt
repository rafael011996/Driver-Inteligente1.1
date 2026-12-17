package br.com.nexo.driver.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.nexo.driver.ui.theme.DriverInteligenteTheme

private val CardShape = RoundedCornerShape(12.dp)

/**
 * Compact overlay inspired by the small green bar layout.
 * Shows 3 main metrics + duration/distance line.
 * Colors follow the filter decision (green / yellow / red).
 */
@Composable
fun OfferOverlayCard(
    model: OfferOverlayUiModel,
    modifier: Modifier = Modifier,
) {
    val decisionColor = statusColor(model.status)
    val contentColor = statusContentColor(model.status)

    val distance = if (model.totalDistance.isAvailable) model.totalDistance.value else "—"
    val durationText = model.totalDuration.ifBlank { "—" }

    Surface(
        modifier = modifier,
        shape = CardShape,
        color = decisionColor,
        shadowElevation = 8.dp,
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Linha de labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                CompactLabel("R$/km", contentColor, Modifier.weight(1f))
                CompactLabel("R$/Hora", contentColor, Modifier.weight(1f))
                CompactLabel("Nota", contentColor, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Linha de valores
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                CompactValue(
                    value = model.ratePerKm.value.removePrefix("R$").trim(),
                    color = contentColor,
                    modifier = Modifier.weight(1f),
                )
                CompactValue(
                    value = model.ratePerHour.value.removePrefix("R$").trim(),
                    color = contentColor,
                    modifier = Modifier.weight(1f),
                )
                CompactValue(
                    value = model.passengerRating.value,
                    color = contentColor,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Linha inferior: tempo + distância
            Text(
                text = "$durationText · $distance",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = contentColor.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CompactLabel(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier,
        textAlign = TextAlign.Center,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        color = color.copy(alpha = 0.9f),
        maxLines = 1,
    )
}

@Composable
private fun CompactValue(
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Text(
        text = value,
        modifier = modifier,
        textAlign = TextAlign.Center,
        fontSize = 18.sp,
        fontWeight = FontWeight.ExtraBold,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun statusColor(status: OverlayStatus): Color = when (status) {
    OverlayStatus.ACCEPT -> DriverInteligenteTheme.statusColors.accept
    OverlayStatus.ANALYZE -> DriverInteligenteTheme.statusColors.analyze
    OverlayStatus.REJECT -> DriverInteligenteTheme.statusColors.reject
    OverlayStatus.UNKNOWN -> DriverInteligenteTheme.statusColors.unknown
}

@Composable
private fun statusContentColor(status: OverlayStatus): Color = when (status) {
    OverlayStatus.ACCEPT -> DriverInteligenteTheme.statusColors.onAccept
    OverlayStatus.ANALYZE -> DriverInteligenteTheme.statusColors.onAnalyze
    OverlayStatus.REJECT -> DriverInteligenteTheme.statusColors.onReject
    OverlayStatus.UNKNOWN -> DriverInteligenteTheme.statusColors.onUnknown
}

// ---------- Previews ----------

@Preview(showBackground = true, backgroundColor = 0xFFF5F5F5, widthDp = 320)
@Composable
private fun OfferOverlayCardAcceptPreview() {
    MaterialTheme {
        OfferOverlayCard(
            model = OfferOverlayUiModel(
                status = OverlayStatus.ACCEPT,
                totalDuration = "1h5m",
                payout = "R$ 119,20",
                ratePerKm = OverlayMetricUi("R$ 2,77", OverlayStatus.ACCEPT),
                ratePerHour = OverlayMetricUi("R$ 110,03", OverlayStatus.ACCEPT),
                passengerRating = OverlayMetricUi("4,71", OverlayStatus.ACCEPT),
                pickup = OverlayMetricUi("1 min · 0,2 km", OverlayStatus.ACCEPT),
                totalDistance = OverlayMetricUi("43 km", OverlayStatus.ACCEPT),
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1C1C1C, widthDp = 320)
@Composable
private fun OfferOverlayCardAnalyzePreview() {
    MaterialTheme {
        OfferOverlayCard(
            model = OfferOverlayUiModel(
                status = OverlayStatus.ANALYZE,
                totalDuration = "22 min",
                payout = "R$ 25,90",
                ratePerKm = OverlayMetricUi("R$ 1,85", OverlayStatus.ANALYZE),
                ratePerHour = OverlayMetricUi("R$ 68,40", OverlayStatus.ANALYZE),
                passengerRating = OverlayMetricUi("4,89", OverlayStatus.ACCEPT),
                pickup = OverlayMetricUi("3 min · 1,2 km", OverlayStatus.ANALYZE),
                totalDistance = OverlayMetricUi("14 km", OverlayStatus.ANALYZE),
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F5F5, widthDp = 320)
@Composable
private fun OfferOverlayCardRejectPreview() {
    MaterialTheme {
        OfferOverlayCard(
            model = OfferOverlayUiModel(
                status = OverlayStatus.REJECT,
                totalDuration = "50 min",
                payout = "R$ 21,70",
                ratePerKm = OverlayMetricUi("R$ 0,71", OverlayStatus.REJECT),
                ratePerHour = OverlayMetricUi("R$ 26,04", OverlayStatus.REJECT),
                passengerRating = OverlayMetricUi("4,93", OverlayStatus.ACCEPT),
                pickup = OverlayMetricUi("12 min · 5,8 km", OverlayStatus.REJECT),
                totalDistance = OverlayMetricUi("30,6 km", OverlayStatus.REJECT),
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}