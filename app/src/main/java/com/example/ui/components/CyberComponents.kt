package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.PatchStatus
import com.example.domain.model.RootAccessRisk
import com.example.domain.model.SeverityLevel
import com.example.domain.model.VulnerabilitySummary
import com.example.domain.system.KernelScanReport
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.NeutralGray
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimatedRadarGlyph(
    modifier: Modifier = Modifier,
    accentColor: Color = PureWhite
) {
    val transition = rememberInfiniteTransition(label = "radar_sweep")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_angle"
    )

    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        drawCircle(
            color = accentColor.copy(alpha = 0.25f),
            radius = radius,
            center = center,
            style = Stroke(width = 1.5f)
        )
        drawCircle(
            color = accentColor.copy(alpha = 0.14f),
            radius = radius * 0.55f,
            center = center,
            style = Stroke(width = 1.2f)
        )

        val rad = (angle - 90f) * (PI / 180.0)
        val endOffset = Offset(
            x = center.x + (radius * cos(rad)).toFloat(),
            y = center.y + (radius * sin(rad)).toFloat()
        )
        drawLine(
            color = accentColor,
            start = center,
            end = endOffset,
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = accentColor,
            radius = 3f,
            center = center
        )
    }
}

@Composable
fun CommandBrandHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(10.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_brand_logo),
                    contentDescription = "$title logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = NeutralGray
                )
            }
        }
    }
}

@Composable
fun KernelScanCard(
    report: KernelScanReport,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("kernel_scan_card"),
        color = SurfaceCard,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, BorderStrong)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Memory,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "KERNEL SCAN COMPLETE",
                        style = MaterialTheme.typography.labelMedium,
                        color = PureWhite
                    )
                }
                Surface(
                    color = PureWhite,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = report.architecture.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = PureBlack,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    color = SurfaceDark,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "LINUX KERNEL",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeutralGray
                        )
                        Text(
                            text = report.baseKernelVersion,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    color = SurfaceDark,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "SECURITY PATCH",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeutralGray
                        )
                        Text(
                            text = report.securityPatchLevel,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Text(
                text = "${report.deviceSummary} · ${report.androidVersion} · ${report.buildTags}",
                style = MaterialTheme.typography.labelSmall,
                color = NeutralGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Release: ${report.kernelRelease}",
                style = MaterialTheme.typography.labelSmall,
                color = NeutralGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PatchStatusColors(status: PatchStatus): Triple<Color, Color, Color> {
    return when (status) {
        PatchStatus.PATCHED -> Triple(PureBlack, PureWhite, PureWhite)
        PatchStatus.PARTIAL_OR_WORKAROUND -> Triple(PureWhite, SurfaceElevated, BorderStrong)
        PatchStatus.UNPATCHED_ZERO_DAY,
        PatchStatus.END_OF_LIFE -> Triple(PureWhite, PureBlack, PureWhite)
        PatchStatus.UNKNOWN -> Triple(NeutralGray, SurfaceCard, BorderSubtle)
    }
}

@Composable
fun PatchStatusBadge(
    status: PatchStatus,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val (fg, bg, border) = PatchStatusColors(status)
    val icon = when (status) {
        PatchStatus.PATCHED -> Icons.Filled.CheckCircle
        PatchStatus.PARTIAL_OR_WORKAROUND -> Icons.Filled.WarningAmber
        PatchStatus.UNPATCHED_ZERO_DAY,
        PatchStatus.END_OF_LIFE -> Icons.Filled.ErrorOutline
        PatchStatus.UNKNOWN -> Icons.Filled.HelpOutline
    }

    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (compact) status.shortLabel else status.label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun RootAccessBadge(
    risk: RootAccessRisk,
    modifier: Modifier = Modifier
) {
    val isConfirmed = risk == RootAccessRisk.CONFIRMED
    val fg = if (isConfirmed) PureBlack else PureWhite
    val bg = if (isConfirmed) PureWhite else SurfaceElevated
    val border = if (isConfirmed) PureWhite else BorderStrong

    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.AdminPanelSettings,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = risk.badgeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SeverityBadge(
    severity: SeverityLevel,
    cvssScore: Double?,
    modifier: Modifier = Modifier
) {
    val (fg, bg, border) = when (severity) {
        SeverityLevel.CRITICAL -> Triple(PureBlack, PureWhite, PureWhite)
        SeverityLevel.HIGH -> Triple(PureWhite, SurfaceElevated, BorderStrong)
        SeverityLevel.MEDIUM -> Triple(OffWhite, SurfaceCard, BorderSubtle)
        SeverityLevel.LOW -> Triple(NeutralGray, SurfaceCard, BorderSubtle)
        SeverityLevel.UNKNOWN -> Triple(NeutralGray, SurfaceCard, BorderSubtle)
    }

    val scoreText = cvssScore?.let { String.format("%.1f", it) }
    val label = if (scoreText != null) "${severity.label} $scoreText" else severity.label

    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, border)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VulnerabilityResultCard(
    item: VulnerabilitySummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("vuln_card_${item.id}"),
        color = SurfaceCard,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.id,
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (item.isActivelyExploited) {
                        Surface(
                            color = SurfaceElevated,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, BorderStrong)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "EXPLOITED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite
                                )
                            }
                        }
                    }
                    SeverityBadge(severity = item.severity, cvssScore = item.cvssScore)
                }
            }

            if (!item.codename.isNullOrBlank()) {
                Text(
                    text = "CODENAME · ${item.codename}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeutralGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodySmall,
                color = NeutralGray,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PatchStatusBadge(status = item.patchStatus, compact = true)

                if (item.canGrantRoot) {
                    RootAccessBadge(
                        risk = item.rootAccessRisk,
                        modifier = Modifier.testTag("vuln_root_badge_${item.id}")
                    )
                }

                if (!item.fixedVersionHint.isNullOrBlank()) {
                    Surface(
                        color = SurfaceElevated,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, BorderSubtle)
                    ) {
                        Text(
                            text = "Fix: ${item.fixedVersionHint}",
                            style = MaterialTheme.typography.labelSmall,
                            color = OffWhite,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.vendorProduct,
                    style = MaterialTheme.typography.labelSmall,
                    color = NeutralGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (!item.dateAddedOrPublished.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item.dateAddedOrPublished,
                        style = MaterialTheme.typography.labelSmall,
                        color = NeutralGray
                    )
                }
            }
        }
    }
}

@Composable
fun CyberLoadingBox(
    message: String,
    title: String = "CHECKING",
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceCard,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AnimatedRadarGlyph(modifier = Modifier.size(34.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = PureWhite
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = NeutralGray
                )
            }
        }
    }
}
