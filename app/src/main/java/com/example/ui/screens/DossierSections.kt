package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AdvisoryReference
import com.example.domain.model.AnalystMessage
import com.example.domain.model.PatchStatus
import com.example.domain.model.RootAccessRisk
import com.example.domain.model.VulnerabilityDossier
import com.example.domain.util.VersionCheckResult
import com.example.ui.components.PatchStatusColors
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.NeutralGray
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PatchVerdictBanner(
    patchStatus: PatchStatus,
    patchSummary: String?,
    patchedVersions: List<String>,
    kevRequiredAction: String?,
    kevDueDate: String?
) {
    val (fg, bg, border) = PatchStatusColors(patchStatus)
    val isLightBg = bg == PureWhite
    val bodyColor = if (isLightBg) PureBlack.copy(alpha = 0.85f) else NeutralGray
    val icon = when (patchStatus) {
        PatchStatus.PATCHED -> Icons.Filled.CheckCircle
        PatchStatus.PARTIAL_OR_WORKAROUND -> Icons.Filled.WarningAmber
        PatchStatus.UNPATCHED_ZERO_DAY,
        PatchStatus.END_OF_LIFE -> Icons.Filled.ErrorOutline
        PatchStatus.UNKNOWN -> Icons.Filled.HelpOutline
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dossier_patch_verdict_banner"),
        color = bg,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, border)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(26.dp)
                )
                Column {
                    Text(
                        text = stringResource(R.string.dossier_patch_status_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = fg.copy(alpha = 0.75f)
                    )
                    Text(
                        text = patchStatus.label,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = fg
                    )
                }
            }

            if (!patchSummary.isNullOrBlank()) {
                Text(
                    text = patchSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = bodyColor
                )
            }

            if (patchedVersions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.dossier_fixed_versions_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = fg.copy(alpha = 0.75f)
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        patchedVersions.take(8).forEach { ver ->
                            Surface(
                                color = if (isLightBg) PureBlack else SurfaceDark,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (isLightBg) PureBlack else BorderSubtle)
                            ) {
                                Text(
                                    text = ver,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (!kevRequiredAction.isNullOrBlank()) {
                Surface(
                    color = if (isLightBg) OffWhite else SurfaceDark,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (isLightBg) BorderStrong else BorderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (!kevDueDate.isNullOrBlank()) {
                                "REQUIRED ACTION · DUE $kevDueDate"
                            } else {
                                "REQUIRED ACTION"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isLightBg) PureBlack else PureWhite
                        )
                        Text(
                            text = kevRequiredAction,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isLightBg) PureBlack.copy(alpha = 0.85f) else NeutralGray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RootAccessVerdictCard(
    canGrantRoot: Boolean,
    risk: RootAccessRisk,
    reason: String
) {
    val bg = if (canGrantRoot && risk == RootAccessRisk.CONFIRMED) PureWhite else SurfaceCard
    val isLightBg = bg == PureWhite
    val titleColor = if (isLightBg) PureBlack else PureWhite
    val labelColor = if (isLightBg) PureBlack.copy(alpha = 0.72f) else NeutralGray
    val bodyColor = if (isLightBg) PureBlack.copy(alpha = 0.85f) else OffWhite
    val borderColor = if (canGrantRoot) PureWhite else BorderSubtle

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dossier_root_access_card"),
        color = bg,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(if (canGrantRoot) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (canGrantRoot) Icons.Filled.AdminPanelSettings else Icons.Filled.Shield,
                    contentDescription = null,
                    tint = titleColor,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = stringResource(R.string.dossier_root_access_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor
                    )
                    Text(
                        text = risk.label,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = titleColor
                    )
                }
            }

            if (reason.isNotBlank()) {
                Text(
                    text = reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = bodyColor
                )
            }
        }
    }
}

@Composable
fun ThingsToAvoidCard(
    thingsToAvoid: List<String>,
    isAiLoading: Boolean
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dossier_things_to_avoid_card"),
        color = SurfaceCard,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.5.dp, PureWhite)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Block,
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = stringResource(R.string.dossier_things_to_avoid_title).uppercase(),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite
                )
            }

            if (thingsToAvoid.isEmpty()) {
                Text(
                    text = if (isAiLoading) {
                        "Analyzing risky versions, unsafe flags, and ineffective workarounds…"
                    } else {
                        "Avoid running unverified affected versions in internet-facing services, and do not rely on unvalidated workarounds instead of official patches."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeutralGray
                )
            } else {
                thingsToAvoid.forEach { item ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(6.dp)
                                .background(PureWhite, RoundedCornerShape(3.dp))
                        )
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OffWhite,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VersionVerifierCard(
    versionInput: String,
    onVersionInputChange: (String) -> Unit,
    onVerify: () -> Unit,
    result: VersionCheckResult?
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceCard,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.dossier_version_check_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = versionInput,
                    onValueChange = onVersionInputChange,
                    placeholder = { Text(stringResource(R.string.dossier_version_check_hint)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onVerify() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PureWhite,
                        unfocusedBorderColor = BorderSubtle,
                        focusedContainerColor = SurfaceDark,
                        unfocusedContainerColor = SurfaceDark,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        cursorColor = PureWhite
                    ),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dossier_version_input")
                )
                Button(
                    onClick = onVerify,
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("dossier_version_verify_button"),
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PureWhite,
                        contentColor = PureBlack
                    )
                ) {
                    Text(
                        text = stringResource(R.string.dossier_version_check_button),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (result != null) {
                val (title, reason, isSafe) = when (result) {
                    is VersionCheckResult.Vulnerable -> Triple("EXPOSED / VULNERABLE", result.reason, false)
                    is VersionCheckResult.Safe -> Triple("PATCHED / SAFE", result.reason, true)
                    is VersionCheckResult.Inconclusive -> Triple("MANUAL CHECK NEEDED", result.reason, false)
                }
                Surface(
                    color = if (isSafe) PureWhite else SurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (isSafe) PureWhite else BorderStrong)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSafe) PureBlack else PureWhite
                        )
                        Text(
                            text = reason,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSafe) PureBlack.copy(alpha = 0.8f) else NeutralGray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReferencesCard(references: List<AdvisoryReference>) {
    val uriHandler = LocalUriHandler.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceCard,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.dossier_references_title).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = NeutralGray
            )
            references.take(6).forEach { ref ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            runCatching { uriHandler.openUri(ref.url) }
                        },
                    color = SurfaceDark,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            if (ref.tags.isNotEmpty()) {
                                Text(
                                    text = ref.tags.joinToString(" · ").uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite
                                )
                            }
                            Text(
                                text = ref.url,
                                style = MaterialTheme.typography.bodySmall,
                                color = NeutralGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open advisory link",
                            tint = PureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AnalystChatCard(
    dossier: VulnerabilityDossier,
    messages: List<AnalystMessage>,
    isReplying: Boolean,
    error: String?,
    onAsk: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val suggestions = remember(dossier.id) {
        listOf(
            "Is there a safe workaround before patching?",
            "How do I check if my system is exposed?",
            "What happens if an attacker exploits this?"
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dossier_analyst_card"),
        color = SurfaceCard,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Psychology,
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = stringResource(R.string.dossier_analyst_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite
                )
            }

            if (messages.isEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    suggestions.forEach { suggestion ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = !isReplying) { onAsk(suggestion) },
                            color = SurfaceDark,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderSubtle)
                        ) {
                            Box(
                                contentAlignment = Alignment.CenterStart,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = suggestion,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OffWhite
                                )
                            }
                        }
                    }
                }
            } else {
                messages.forEach { msg ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = if (msg.isUser) SurfaceElevated else SurfaceDark,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (msg.isUser) BorderStrong else BorderSubtle
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (msg.isUser) "YOU" else "LC ANALYST",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (msg.isUser) PureWhite else NeutralGray
                            )
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = OffWhite
                            )
                        }
                    }
                }
            }

            if (isReplying) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = PureWhite
                    )
                    Text(
                        text = "Analyzing…",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeutralGray
                    )
                }
            }

            if (!error.isNullOrBlank()) {
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.dossier_analyst_hint),
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PureWhite,
                        unfocusedBorderColor = BorderSubtle,
                        focusedContainerColor = SurfaceDark,
                        unfocusedContainerColor = SurfaceDark,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        cursorColor = PureWhite
                    ),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dossier_analyst_input")
                )
                IconButton(
                    onClick = {
                        if (input.isNotBlank() && !isReplying) {
                            onAsk(input)
                            input = ""
                        }
                    },
                    enabled = input.isNotBlank() && !isReplying,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("dossier_analyst_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.dossier_analyst_send),
                        tint = if (input.isNotBlank() && !isReplying) PureWhite else NeutralGray
                    )
                }
            }
        }
    }
}
