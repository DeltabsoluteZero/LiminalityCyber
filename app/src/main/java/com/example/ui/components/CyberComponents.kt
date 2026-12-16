package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.PatchStatus
import com.example.domain.model.RootAccessRisk
import com.example.domain.model.SeverityLevel
import com.example.domain.model.VulnerabilitySummary
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.DimSurface
import com.example.ui.theme.MutedGray
import com.example.ui.theme.NeutralGray
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimatedRadarGlyph(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    active: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "radar_sweep")
    val sweepAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep_angle"
    )

    Canvas(modifier = modifier.size(size)) {
        val radius = this.size.minDimension / 2f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)

        drawCircle(
            color = BorderStrong,
            radius = radius,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(
            color = BorderSubtle,
            radius = radius * 0.6f,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(
            color = PureWhite,
            radius = 2.dp.toPx(),
            center = center
        )

        if (active) {
            val rad = Math.toRadians(sweepAngle.toDouble())
            val end = Offset(
                x = center.x + (radius * cos(rad)).toFloat(),
                y = center.y + (radius * sin(rad)).toFloat()
            )
            drawLine(
                color = PureWhite,
                start = center,
                end = end,
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun CommandBrandHeader(
    title: String = "LIMINALITY // CYBER",
    subtitle: String = "KERNEL & CVE INTELLIGENCE",
    scanning: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = NeutralGray
            )
        }
        AnimatedRadarGlyph(active = scanning)
    }
}

@Composable
fun PatchStatusBadge(
    status: PatchStatus,
    modifier: Modifier = Modifier
) {
    val (label, containerColor, contentColor, borderColor) = when (status) {
        PatchStatus.PATCHED -> Quadruple("PATCHED", SurfaceElevated, OffWhite, BorderSubtle)
        PatchStatus.PARTIAL_OR_WORKAROUND -> Quadruple("WORKAROUND", SurfaceCard, NeutralGray, BorderStrong)
        PatchStatus.UNPATCHED_ZERO_DAY -> Quadruple("ZERO-DAY", PureWhite, PureBlack, PureWhite)
        PatchStatus.END_OF_LIFE -> Quadruple("EOL // UNPATCHED", DimSurface, OffWhite, BorderStrong)
        PatchStatus.UNKNOWN -> Quadruple("UNVERIFIED", SurfaceDark, MutedGray, BorderSubtle)
    }

    MonochromePillBadge(
        label = label,
        containerColor = containerColor,
        contentColor = contentColor,
        borderColor = borderColor,
        modifier = modifier
    )
}

@Composable
fun RootAccessBadge(
    risk: RootAccessRisk,
    modifier: Modifier = Modifier
) {
    val (label, containerColor, contentColor, borderColor) = when (risk) {
        RootAccessRisk.CONFIRMED -> Quadruple("ROOT: CONFIRMED", PureWhite, PureBlack, PureWhite)
        RootAccessRisk.LIKELY -> Quadruple("ROOT: LIKELY", SurfaceElevated, OffWhite, BorderStrong)
        RootAccessRisk.NONE -> Quadruple("ROOT: NONE", SurfaceDark, MutedGray, BorderSubtle)
    }

    MonochromePillBadge(
        label = label,
        containerColor = containerColor,
        contentColor = contentColor,
        borderColor = borderColor,
        modifier = modifier
    )
}

@Composable
fun SeverityBadge(
    severity: SeverityLevel,
    cvssScore: Double? = null,
    modifier: Modifier = Modifier
) {
    val scoreSuffix = cvssScore?.let { " ${String.format("%.1f", it)}" }.orEmpty()
    val (label, containerColor, contentColor, borderColor) = when (severity) {
        SeverityLevel.CRITICAL -> Quadruple("CRITICAL$scoreSuffix", PureWhite, PureBlack, PureWhite)
        SeverityLevel.HIGH -> Quadruple("HIGH$scoreSuffix", SurfaceElevated, PureWhite, BorderStrong)
        SeverityLevel.MEDIUM -> Quadruple("MEDIUM$scoreSuffix", SurfaceCard, OffWhite, BorderSubtle)
        SeverityLevel.LOW -> Quadruple("LOW$scoreSuffix", SurfaceDark, NeutralGray, BorderSubtle)
        SeverityLevel.UNKNOWN -> Quadruple("N/A", SurfaceDark, MutedGray, BorderSubtle)
    }

    MonochromePillBadge(
        label = label,
        containerColor = containerColor,
        contentColor = contentColor,
        borderColor = borderColor,
        modifier = modifier
    )
}

@Composable
private fun MonochromePillBadge(
    label: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    borderColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(contentColor)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
fun KernelScanCard(
    deviceLabel: String,
    kernelRelease: String,
    architecture: String,
    securityPatchLevel: String,
    overallStatus: PatchStatus,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "HOST TELEMETRY",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedGray
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = deviceLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                PatchStatusBadge(status = overallStatus)
            }

            HorizontalDivider(color = BorderSubtle, thickness = 1.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryCell(
                    label = "KERNEL",
                    value = kernelRelease,
                    modifier = Modifier.weight(1.4f)
                )
                TelemetryCell(
                    label = "ARCH",
                    value = architecture,
                    modifier = Modifier.weight(0.7f)
                )
                TelemetryCell(
                    label = "SPL",
                    value = securityPatchLevel,
                    modifier = Modifier.weight(0.9f)
                )
            }
        }
    }
}

@Composable
private fun TelemetryCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceDark)
            .border(1.dp, BorderSubtle, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedGray
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = OffWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VulnerabilityResultCard(
    vulnerability: VulnerabilitySummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = SurfaceCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (vulnerability.isActivelyExploited) BorderStrong else BorderSubtle
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = vulnerability.id,
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite
                )
                SeverityBadge(
                    severity = vulnerability.severity,
                    cvssScore = vulnerability.cvssScore
                )
            }

            Text(
                text = vulnerability.title,
                style = MaterialTheme.typography.titleSmall,
                color = OffWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = vulnerability.description,
                style = MaterialTheme.typography.bodySmall,
                color = NeutralGray,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PatchStatusBadge(status = vulnerability.patchStatus)
                RootAccessBadge(risk = vulnerability.rootAccessRisk)
                if (vulnerability.isActivelyExploited) {
                    MonochromePillBadge(
                        label = "KEV // EXPLOITED",
                        containerColor = PureWhite,
                        contentColor = PureBlack,
                        borderColor = PureWhite
                    )
                }
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
