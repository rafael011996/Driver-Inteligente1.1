package br.com.nexo.driver.overlay

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.nexo.driver.ui.theme.DriverInteligenteTheme

private val CardShape = RoundedCornerShape(14.dp)
private val TagShape = RoundedCornerShape(14.dp)

/**
 * Compact, non-interactive "traffic light" card shown above an offer in the driver app.
 *
 * Top to bottom: a speech-bubble tag with the verdict, one line with total time and distance,
 * and a single row of four metrics, each with a thin vertical bar in its filter colour. The
 * offer's own price is already visible in the ride app, so it is not repeated here.
 */
@Composable
fun OfferOverlayCard(
    model: OfferOverlayUiModel,
    modifier: Modifier = Modifier,
) {
    val decisionColor = statusColor(model.status)
    val distance = if (model.totalDistance.isAvailable) model.totalDistance.value else "—"
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusTag(model.status)
            if (model.isTowardHome) {
                Spacer(Modifier.width(8.dp))
                HomeBadge()
            }
        }
        TagTail(color = decisionColor, modifier = Modifier.padding(start = 26.dp))
        Surface(
            shape = CardShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, decisionColor),
            tonalElevation = 0.dp,
            shadowElevation = 10.dp,
        ) {
            Column {
                Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 9.dp, bottom = 9.dp)) {
                    Text(
                        text = "${model.totalDuration} · $distance",
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(7.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant),
                    )
                    Spacer(Modifier.height(7.dp))
                    OverlayMetricRow(model)
                }
                // The thicker bottom edge of the card, in the decision colour.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .background(decisionColor),
                )
            }
        }
    }
}

/** The rounded verdict label with a small status glyph, e.g. "(!) ANALISAR". */
@Composable
private fun StatusTag(status: OverlayStatus) {
    val color = statusColor(status)
    val onColor = statusContentColor(status)
    Surface(
        shape = TagShape,
        color = color,
        shadowElevation = 6.dp,
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(onColor.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = statusGlyph(status),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = onColor,
                )
            }
            Spacer(Modifier.width(7.dp))
            Text(
                text = statusLabel(status),
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                fontWeight = FontWeight.ExtraBold,
                color = onColor,
                letterSpacing = 0.5.sp,
                maxLines = 1,
            )
        }
    }
}

/** The small downward-pointing tip that joins the tag to the card. */
@Composable
private fun TagTail(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 16.dp, height = 8.dp)) {
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width / 2f, size.height)
            close()
        }
        drawPath(path, color)
    }
}

@Composable
private fun OverlayMetricRow(model: OfferOverlayUiModel) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        model.gridFields.forEach { field ->
            OverlayMetricCell(
                label = field.label,
                metric = model.metricFor(field),
                modifier = Modifier.weight(1f),
            )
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
    val raw = if (metric.isAvailable) metric.value else "—"
    // "3 min · 537 m" does not fit in one narrow column, so it is stacked on two lines.
    val parts = raw.split(" · ")
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Row(
            modifier = Modifier.height(36.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight(0.8f)
                    .clip(RoundedCornerShape(50))
                    .background(color),
            )
            Spacer(Modifier.width(5.dp))
            if (parts.size == 2) {
                Column(verticalArrangement = Arrangement.Center) {
                    Text(
                        text = parts[0],
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                    Text(
                        text = parts[1],
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            } else {
                Text(
                    text = raw.removePrefix("R$").trim(),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun statusLabel(status: OverlayStatus): String = when (status) {
    OverlayStatus.ACCEPT -> "ACEITAR"
    OverlayStatus.ANALYZE -> "ANALISAR"
    OverlayStatus.REJECT -> "RECUSAR"
    OverlayStatus.UNKNOWN -> "DADOS PARCIAIS"
}

private fun statusGlyph(status: OverlayStatus): String = when (status) {
    OverlayStatus.ACCEPT -> "✓"
    OverlayStatus.ANALYZE -> "!"
    OverlayStatus.REJECT -> "✕"
    OverlayStatus.UNKNOWN -> "?"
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
