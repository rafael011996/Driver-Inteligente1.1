package br.com.nexo.driver.overlay

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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

private val CardShape = RoundedCornerShape(14.dp)
private val BlackBackground = Color(0xFF121212)

/**
 * Compact overlay: black background + colored border (traffic light).
 * Clean 3-column metrics + duration/distance line.
 */
@Composable
fun OfferOverlayCard(
    model: OfferOverlayUiModel,
    modifier: Modifier = Modifier,
) {
    val borderColor = statusColor(model.status)
    val distance = if (model.totalDistance.isAvailable) model.totalDistance.value else "—"
    val durationText = model.totalDuration.ifBlank { "—" }

    Surface(
        modifier = modifier.fillMaxWidth(0.92f),
        shape = CardShape,
        color = BlackBackground,
        border = BorderStroke(2.5.dp, borderColor),
        shadowElevation = 10.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                MetricLabel("R$/km", Modifier.weight(1f))
                MetricLabel("R$/Hora", Modifier.weight(1f))
                MetricLabel("Nota", Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Values
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                MetricValue(
                    value = cleanValue(model.ratePerKm.value),
                    modifier = Modifier.weight(1f),
                )
                MetricValue(
                    value = cleanValue(model.ratePerHour.value),
                    modifier = Modifier.weight(1f),
                )
                MetricValue(
                    value = cleanValue(model.passengerRating.value),
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Duration + distance
            Text(
                text = "$durationText · $distance",
                color = Color(0xFFCCCCCC),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun MetricLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        color = Color(0xFFAAAAAA),
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.Center,
        maxLines = 1,
    )
}

@Composable
private fun MetricValue(value: String, modifier: Modifier = Modifier) {
    Text(
        text = value,
        modifier = modifier,
        color = Color.White,
        fontSize = 20.sp,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

private fun cleanValue(raw: String): String {
    return raw.removePrefix("R$").trim()
}

@Composable
private fun statusColor(status: OverlayStatus): Color = when (status) {
    OverlayStatus.ACCEPT -> DriverInteligenteTheme.statusColors.accept
    OverlayStatus.ANALYZE -> DriverInteligenteTheme.statusColors.analyze
    OverlayStatus.REJECT -> DriverInteligenteTheme.statusColors.reject
    OverlayStatus.UNKNOWN -> DriverInteligenteTheme.statusColors.unknown
}

// ---------- Previews ----------

@Preview(showBackground = true, backgroundColor = 0xFF333333, widthDp = 340)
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

@Preview(showBackground = true, backgroundColor = 0xFF333333, widthDp = 340)
@Composable
private fun OfferOverlayCardAnalyzePreview() {
    MaterialTheme {
        OfferOverlayCard(
            model = OfferOverlayUiModel(
                status = OverlayStatus.ANALYZE,
                totalDuration = "34 min",
                payout = "R$ 20,59",
                ratePerKm = OverlayMetricUi("R$ 1,51", OverlayStatus.ANALYZE),
                ratePerHour = OverlayMetricUi("R$ 36,33", OverlayStatus.ANALYZE),
                passengerRating = OverlayMetricUi("4,90", OverlayStatus.ACCEPT),
                pickup = OverlayMetricUi("7 min · 1,7 km", OverlayStatus.ANALYZE),
                totalDistance = OverlayMetricUi("13,6 km", OverlayStatus.ANALYZE),
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF333333, widthDp = 340)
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