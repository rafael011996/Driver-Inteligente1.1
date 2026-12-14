package br.com.nexo.driver.overlay

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.nexo.driver.ui.theme.DriverInteligenteTheme

private val OverlayShape = RoundedCornerShape(18.dp)

/**
 * A compact, non-interactive "traffic light" card meant to sit above an offer in the driver app.
 *
 * Layout, top to bottom: a solid band in the decision colour with the verdict and the total
 * time/distance; the payout (shown once, with its own colour bar); and a 2×2 grid of derived
 * metrics, each with a coloured bar under the number. Numbers stay in the high-contrast text
 * colour and the bar carries the filter result, so the card remains readable in light and dark.
 */
@Composable
fun OfferOverlayCard(
    model: OfferOverlayUiModel,
    modifier: Modifier = Modifier,
) {
    val decisionColor = statusColor(model.status)
    val payoutColor = statusColor(
        if (model.isPayoutAvailable) model.payoutStatus else OverlayStatus.UNKNOWN,
    )
    val background = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.94f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val textColor = MaterialTheme.colorScheme.onSurface
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = OverlayShape,
        color = background,
        border = BorderStroke(2.dp, decisionColor),
        tonalElevation = 0.dp,
        shadowElevation = 12.dp,
    ) {
        Column {
            DecisionBand(model)
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "VALOR DA CORRIDA",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = labelColor,
                            letterSpacing = 1.sp,
                            maxLines = 1,
                        )
                        Text(
                            text = model.payout,
                            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 32.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(3.dp))
                        ColorBar(color = payoutColor, modifier = Modifier.width(88.dp))
                    }
                    if (model.isTowardHome) {
                        Spacer(Modifier.width(8.dp))
                        HomeBadge()
                    }
                }

                Spacer(Modifier.height(10.dp))
                OverlayMetricGrid(model)
            }
        }
    }
}

/** Full-width coloured header: the verdict on the left, total time and distance on the right. */
@Composable
private fun DecisionBand(model: OfferOverlayUiModel) {
    val color = statusColor(model.status)
    val onColor = statusContentColor(model.status)
    val distance = if (model.totalDistance.isAvailable) model.totalDistance.value else "—"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(color)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = statusLabel(model.status),
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
            fontWeight = FontWeight.ExtraBold,
            color = onColor,
            letterSpacing = 1.sp,
            maxLines = 1,
        )
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(
            text = "${model.totalDuration} · $distance",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = onColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun OverlayMetricGrid(model: OfferOverlayUiModel) {
    val metrics = model.gridFields.map { field -> field.label to model.metricFor(field) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OverlayMetricCell(metrics[0].first, metrics[0].second, Modifier.weight(1f))
            OverlayMetricCell(metrics[1].first, metrics[1].second, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OverlayMetricCell(metrics[2].first, metrics[2].second, Modifier.weight(1f))
            OverlayMetricCell(metrics[3].first, metrics[3].second, Modifier.weight(1f))
        }
    }
}

@Composable
private fun OverlayMetricCell(
    label: String,
    metric: OverlayMetricUi,
    modifier: Modifier = Modifier,
) {
    val color = statusColor(if (metric.isAvailable) metric.status else OverlayStatus.UNKNOWN)
    val value = if (metric.isAvailable) metric.value else "—"
    // Long values such as "3 min · 1,2 km" get a slightly smaller size so they stay on one line.
    val valueSize = if (value.length > 11) 18.sp else 21.sp
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontSize = valueSize),
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(3.dp))
        ColorBar(color = color, modifier = Modifier.fillMaxWidth())
    }
}

/** The small coloured bar under a number: green, yellow, red or grey for "no data". */
@Composable
private fun ColorBar(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(5.dp)
            .clip(RoundedCornerShape(50))
            .background(color),
    )
}

private fun statusLabel(status: OverlayStatus): String = when (status) {
    OverlayStatus.ACCEPT -> "ACEITAR"
    OverlayStatus.ANALYZE -> "ANALISAR"
    OverlayStatus.REJECT -> "RECUSAR"
    OverlayStatus.UNKNOWN -> "DADOS PARCIAIS"
}

@Composable
private fun HomeBadge() {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f),
    ) {
        Text(
            text = "⌂ Próximo de casa",
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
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

@Preview(showBackground = true, backgroundColor = 0xFFF5F5F5, widthDp = 380)
@Composable
private fun OfferOverlayCardAcceptPreview() {
    MaterialTheme {
        OfferOverlayCard(
            model = OfferOverlayUiModel(
                status = OverlayStatus.ACCEPT,
                totalDuration = "22 min",
                payout = "R$ 25,90",
                ratePerKm = OverlayMetricUi("R$ 2,50", OverlayStatus.ACCEPT),
                ratePerHour = OverlayMetricUi("R$ 70,64", OverlayStatus.ACCEPT),
                passengerRating = OverlayMetricUi("4,95", OverlayStatus.ACCEPT),
                pickup = OverlayMetricUi("3 min · 1,2 km", OverlayStatus.ACCEPT),
                isTowardHome = true,
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1C1C1C, widthDp = 380)
@Composable
private fun OfferOverlayCardReviewPreview() {
    MaterialTheme {
        OfferOverlayCard(
            model = OfferOverlayUiModel(
                status = OverlayStatus.ANALYZE,
                totalDuration = "17 min",
                payout = "R$ 13,58",
                ratePerKm = OverlayMetricUi("R$ 1,29", OverlayStatus.REJECT),
                ratePerHour = OverlayMetricUi("R$ 47,93", OverlayStatus.ACCEPT),
                passengerRating = OverlayMetricUi("4,89", OverlayStatus.ACCEPT),
                pickup = OverlayMetricUi("3 min · 1,2 km", OverlayStatus.ANALYZE),
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F5F5, widthDp = 380)
@Composable
private fun OfferOverlayCardRejectPreview() {
    MaterialTheme {
        OfferOverlayCard(
            model = OfferOverlayUiModel(
                status = OverlayStatus.REJECT,
                totalDuration = "50 min",
                payout = "R$ 21,70",
                payoutStatus = OverlayStatus.REJECT,
                totalDistance = OverlayMetricUi("30,6 km", OverlayStatus.UNKNOWN),
                ratePerKm = OverlayMetricUi("R$ 0,71", OverlayStatus.REJECT),
                ratePerHour = OverlayMetricUi("R$ 26,04", OverlayStatus.REJECT),
                passengerRating = OverlayMetricUi("4,93", OverlayStatus.ACCEPT),
                pickup = OverlayMetricUi("12 min · 5,8 km", OverlayStatus.REJECT),
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}
